package com.moke.wp.wx_weimai.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.moke.wp.wx_weimai.config.es.MovieRepository;
import com.moke.wp.wx_weimai.config.util.Result;
import com.moke.wp.wx_weimai.entity.Days;
import com.moke.wp.wx_weimai.entity.MovieWish;
import com.moke.wp.wx_weimai.entity.User;
import com.moke.wp.wx_weimai.entity.Vo.MoviePhoto;
import com.moke.wp.wx_weimai.mapper.DaysMapper;
import com.moke.wp.wx_weimai.mapper.MovieWishMapper;
import com.moke.wp.wx_weimai.mapper.TimesMapper;
import com.moke.wp.wx_weimai.config.util.PageBean;
import com.moke.wp.wx_weimai.entity.Movie;
import com.moke.wp.wx_weimai.mapper.MovieMapper;
import org.apache.mahout.cf.taste.common.TasteException;
import org.apache.mahout.cf.taste.impl.neighborhood.NearestNUserNeighborhood;
import org.apache.mahout.cf.taste.impl.recommender.GenericUserBasedRecommender;
import org.apache.mahout.cf.taste.impl.similarity.PearsonCorrelationSimilarity;
import org.apache.mahout.cf.taste.model.DataModel;
import org.apache.mahout.cf.taste.recommender.RecommendedItem;
import org.apache.mahout.cf.taste.recommender.Recommender;
import org.apache.mahout.cf.taste.similarity.UserSimilarity;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
public class MoviceService {
    @Autowired
    private RedisTemplate redisTemplate;
    @Autowired
    private MovieMapper movieMapper;
    @Autowired
    private MovieWishMapper movieWishMapper;
    @Autowired
    private MovieRepository movieRepository;
    @Autowired
    private DaysMapper daysMapper;
    @Autowired
    private TimesMapper timesMapper;
    @Autowired
    private DataModel dataModel;


    public PageBean<Movie> getList(Integer pageNum, Integer limit,String addr) {
        String key = "movieHot,"+pageNum+","+limit;
        PageBean<Movie> moviePageBean = (PageBean<Movie>)redisTemplate.opsForValue().get(key);
        if(moviePageBean!=null){
            return moviePageBean;
        }
        PageHelper.startPage(pageNum, limit);
        List<Movie> movieList = movieMapper.getList(addr);
        PageInfo pageInfo = new PageInfo(movieList);
        PageBean<Movie> page = new PageBean<Movie>();
        page.setPc(pageInfo.getPageNum());
        page.setPs(pageInfo.getPageSize());
        page.setTr(pageInfo.getPages());
        page.setBeanList(movieList);
        redisTemplate.opsForValue().set(key, page);
        redisTemplate.expire(key,1, TimeUnit.MINUTES);
        return page;
    }

    /**
     * 查询个性推荐电影列表
     *
     * @return 电影结果列表
     */
    public Result getRecommendMovieList() {
        // 存放最终的电影推荐列表数据
        Set<Movie> movies = new HashSet<>();

        // 获取当前用户信息
        Subject subject = SecurityUtils.getSubject();
        User user = (User)subject.getPrincipal();

        if (user == null) {
            // 如果用户信息为空，则获取所有电影中想看人数最多的电影，然后根据这个电影的类型来推荐
            queryMoviesByPopType(movies);
        } else {
            // 查询当前用户想看的电影数据
            MovieWish wish = movieWishMapper.getByUserId(user.getId());
            if (wish == null || wish.getMovieId() == null) {
                // 如果用户想看的电影为空，则获取所有电影中想看人数最多的电影，然后根据这个电影的类型来推荐
                queryMoviesByPopType(movies);
            } else {
                // 查询电影信息，获取用户想看电影的类型
                Movie movie = movieMapper.getMovieById(wish.getMovieId());
                // 根据想看电影的类型查询推荐电影列表
                movies.addAll(userBasedRecommender(wish.getMovieId(), movie.getCat(), user.getId(), 10));
            }
        }
        // 经过以上算法后，数量不足，则使用默认电影列表补充
        if (movies.size() < 3) {
            movies.addAll(movieMapper.getDefaultMovieList(7));
        }
        return new Result(movies);
    }

    /**
     * 获取所有电影中想看人数最多的电影，然后根据这个电影的类型来推荐
     */
    private void queryMoviesByPopType(Set<Movie> movies) {
        List<Movie> moviePop = movieMapper.getMoviePop();
        if (moviePop != null && moviePop.size() > 0) {
            movies.addAll(getLikeMovieList(moviePop.get(0).getId(), moviePop.get(0).getCat(), 10));
        }
    }

    /**
     * 根据这个电影的类型来推荐电影列表
     */
    public List<Movie> getLikeMovieList(Integer movieId, String cat,Integer limit){
        return movieMapper.getLikeMovieList(movieId,cat,limit);
    }
    public List<Movie> getWishMovieList(Integer userId){
        return movieMapper.getWishMovieList(userId);
    }

    /**
     * 基于用户来根据这个电影的类型来推荐电影列表
     */
    public Set<Movie> userBasedRecommender(Integer movieId, String cat, Integer userId, Integer size){
        UserSimilarity similarity  = null;
        Set<Movie> recommendItems = new HashSet<>();
        try {
            similarity = new PearsonCorrelationSimilarity(dataModel);
            NearestNUserNeighborhood  neighbor = new NearestNUserNeighborhood(2, similarity, dataModel);
            Recommender recommender = new GenericUserBasedRecommender(dataModel, neighbor,similarity);
            List<RecommendedItem> recommendations = recommender.recommend(userId, size);
            for(int i = 0 ; i < recommendations.size() ; i++) {
                RecommendedItem recommendedItem=recommendations.get(i);
                recommendItems.add(movieMapper.selectById(recommendedItem.getItemID()));
            }
        } catch (TasteException e) {
            e.printStackTrace();
        }
        if(recommendItems.size()<3){
            recommendItems.addAll(movieMapper.getLikeMovieList(movieId,cat,3-recommendItems.size()));
        }
        return recommendItems;
    }

    public PageBean<Movie> getWait(Integer pageNum, Integer limit) {
        String key = "movieWait,"+pageNum+","+limit;
        PageBean<Movie> moviePageBean = (PageBean<Movie>)redisTemplate.opsForValue().get(key);
        if(moviePageBean!=null){
            return moviePageBean;
        }
        PageHelper.startPage(pageNum, limit);
        List<Movie> movieList = movieMapper.getWait();
        PageInfo pageInfo = new PageInfo(movieList);
        PageBean<Movie> page = new PageBean<Movie>();
        page.setPc(pageInfo.getPageNum());
        page.setPs(pageInfo.getPageSize());
        page.setTr(pageInfo.getPages());
        page.setBeanList(movieList);
        redisTemplate.opsForValue().set(key, page);
        redisTemplate.expire(key,1, TimeUnit.MINUTES);
        return page;
    }

    public List<Movie> getMoviePop() {
        String key = "moviePop";
        List<Movie> movies = (List<Movie>)redisTemplate.opsForValue().get(key);
        if(movies!=null){
            return movies;
        }
        List<Movie> movieList = movieMapper.getMoviePop();
        redisTemplate.opsForValue().set(key, movieList);
        redisTemplate.expire(key,1, TimeUnit.MINUTES);
        return movieList;
    }

    public MoviePhoto getMovieById(Integer id) {
        Movie movie = movieMapper.getMovieById(id);
        MoviePhoto moviePhoto = new MoviePhoto(movie);
        return moviePhoto;
    }

    public void updateWish(Integer userId,Integer movieId) {
        MovieWish movieWish = movieWishMapper.getByUserAndMovie(userId,movieId);
        if(movieWish!=null){
            movieWishMapper.deletById(movieWish.getId());
            movieMapper.upWish(movieId,-1);
        }else {
            movieWishMapper.addWish(userId,movieId);
            movieMapper.upWish(movieId, 1);
        }
    }

    public MovieWish getIsWish(Integer userId, Integer movieId) {
        return movieWishMapper.getByUserAndMovie(userId,movieId);
    }

    public Movie getMovieByName(String movieName) {
        return movieMapper.getMovieByName(movieName);
    }

    public void insertMovie(Movie movie) {
        if(movie.getShowst() != null && movie.getShowst()==3)
            movie.setGlobalreleased(true);
        movieMapper.insert(movie);
//        movieRepository.index(movie);
    }

    public List<Movie> getDaysByCinemaIdAndMovieId(Integer cinemaId,Integer movieId) {
        List<Movie> movies = movieMapper.getMovieByCinemaIdAndDay(cinemaId);
        Movie movie = null;
        //查询电影的排片
        for(int i=0;i<movies.size();i++){
            List<Days> daysList = daysMapper.getDaysByCinemaIdAndMovieId(cinemaId,movies.get(i).getId());
            for(Days days : daysList){
                days.setTimes(timesMapper.getByDaysId(days.getId(),days.getDay()));
            }
            movies.get(i).setMovieDays(daysList);
            if(movieId!=null && movies.get(i).getId()==movieId)
                movie = movies.get(i);
        }
        //选择的电影放在首位
        if(movie!=null) {
            int x = movies.indexOf(movie);
            if (x > 0 && movies.size() > 1) {
                Movie tmp = movies.get(x);
                movies.set(x, movies.get(0));
                movies.set(0, tmp);
            }
        }
        return movies;
    }

    public PageBean<Movie> getMovies(Integer pageNum, Integer limit, String keyword) {
        PageHelper.startPage(pageNum,limit);
        List<Movie> movies = movieMapper.getMovies(keyword);
        for(Movie movie : movies){
            if(movie.getPhotos()!=null)
                movie.setPhotosList(movie.getPhotos().split(","));
        }
        PageBean<Movie> page = new PageBean<>();
        PageInfo pageInfo = new PageInfo(movies);
        page.setPc(pageInfo.getPageNum());
        page.setTr(pageInfo.getPages());
        page.setPs(pageInfo.getPageSize());
        page.setBeanList(movies);
        return page;
    }

    public void update(Movie inMovie) {
        if(inMovie.getShowst()==3)
            inMovie.setGlobalreleased(true);
        else
            inMovie.setGlobalreleased(false);
        movieMapper.updateById(inMovie);
    }

    public void deleteById(Integer movieId) {
        movieMapper.deleteById(movieId);
    }

    public List<Movie> getAllMovie() {
        return movieMapper.getAllMovie();
    }

}
