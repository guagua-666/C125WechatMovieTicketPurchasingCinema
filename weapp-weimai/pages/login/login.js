const app = getApp();
Page({

  /**
   * 页面的初始数据
   */
  data: {
    name: '',
    password: ''
  },
  onLogin() {
    const { name, password, confirmPassword, phone, gender } = this.data;
    // 简单的非空验证
    if (!name ||!password) {
        wx.showToast({
            title: '请填写完整信息',
            icon: 'none',
            duration: 2000,
        });
        return;
    }
    var that = this;
    wx.request({
      url: app.globalData.url + '/user/login',
      method: 'POST',
      header: {
        'content-type': 'application/x-www-form-urlencoded'
      },
      data: this.data,
      success: function(res) {
        if (res.data.state == 200) {
          const userInfo = res.data
          wx.setStorage({
            key: 'userInfo',
            data: userInfo
          })
          wx.showToast({
            title: '登录成功',
            icon: 'success',
            duration: 2000,
          });
          wx.switchTab({
            url: '/pages/user/user',
          })
        } else {
          wx.showToast({
            title: res.data.message,
            icon: 'error',
            duration: 2000,
          });
        }
      }
    })
  },
  onUsernameInput(e) {
    this.setData({
      name: e.detail.value,
    });
  },
  onPasswordInput(e) {
      this.setData({
          password: e.detail.value,
      });
  },
  /**
   * 生命周期函数--监听页面加载
   */
  onLoad(options) {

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