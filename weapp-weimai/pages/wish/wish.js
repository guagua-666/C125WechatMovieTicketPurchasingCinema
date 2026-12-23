const app = getApp();
Page({

  /**
   * 页面的初始数据
   */
  data: {
    itemsShow: []
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad(options) {
    this.getMovieList()
  },

  /**
   * 生命周期函数--监听页面初次渲染完成
   */
  onReady() {

  },

  /**
   * 生命周期函数--监听页面显示
   */
  onShow() {

  },
  getMovieList: function() {
    var that = this;
    wx.getStorage({
      key: 'userInfo',
      success: function(res1) {
        wx.request({
          url: app.globalData.url +'/home/getWishMovieList',
          method: 'GET',
          header: {
            'Accept': 'application/json',
            'token': res1.data.data.token
          },
          success: function (res) {
            const itemsShow = res.data.data;
            that.setData({
              itemsShow: itemsShow
            })
          }
        })
      }
    })
    
  },
  /**
   * 生命周期函数--监听页面隐藏
   */
  onHide() {

  },

  /**
   * 生命周期函数--监听页面卸载
   */
  onUnload() {

  },

  /**
   * 页面相关事件处理函数--监听用户下拉动作
   */
  onPullDownRefresh() {

  },

  /**
   * 页面上拉触底事件的处理函数
   */
  onReachBottom() {

  },

  /**
   * 用户点击右上角分享
   */
  onShareAppMessage() {

  }
})