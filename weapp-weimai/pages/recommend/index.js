//index.js
//获取应用实例
const app = getApp();
const util = require('../../utils/util.js')
Page( {
  data: {
    itemsShow: [], 
  },

  onLoad: function() {
    var that = this
    //调用应用实例的方法获取全局数据
    that.getMovieList();
  },
  getMovieList: function() {
    var that = this;
    //playingList
    
    wx.getStorage({
      key: 'userInfo',
      success: function(res1) {
        wx.request({
          url: app.globalData.url +'/home/getRecommendMovieList',
          method: 'GET',
          header: {
            'Accept': 'application/json',
            'token': res1.data.data.token
          },
          success: function (res) {
            const itemsShow = that.data.itemsShow.concat(res.data.data);
            that.setData({
              itemsShow: itemsShow
            })
          }
        })
      }
    })
  },
  onShow: function () {
    if (app.globalData.selectCity) {
      this.setData({
        city: app.globalData.selectCity.cityName
      })
    }
  }
})
