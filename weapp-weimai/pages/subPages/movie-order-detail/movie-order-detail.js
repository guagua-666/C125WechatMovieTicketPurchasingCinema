const app = getApp();
const util = require("../../../utils/util.js");
Page({
  data:{
    order:null
  },
  onLoad(opt){
    const paramsObj = JSON.parse(opt.paramsStr)
    console.log(paramsObj);
    this.initData(paramsObj)
  },
  initData(order){
    this.setData({
      order
    })
  },
  goToRefund(event) {
    wx.getStorage({
      key: 'userInfo',
      success: function (res1) {
        wx.request({
          url: app.globalData.url +'/order/refund',
          method: "POST",
          header:{
            'content-type': 'application/x-www-form-urlencoded',
            'token': res1.data.data.token
          },
          data: {
            orderId: event.currentTarget.dataset.id
          },
          success(res){
            console.log(res);
            if(res.data.state === 202){
              wx.showModal({
                content: '您还未登录',
                success(res) {
                  wx.switchTab({
                    url: '/pages/user/user',
                  })
                }
              })
            }else if (res.data.state === 200) {
              wx.showToast({
                title: '退票成功',
              })
              wx.switchTab({
                url: '/pages/user/user',
              })
            } else {
              wx.showToast({
                title: '退票失败',
              })
            }
          }
        })
      },
      fail: function (res1){
        wx.showModal({
          content: '您还未登录',
          success(res) {
            wx.switchTab({
              url: '/pages/user/user',
            })
          }
        })
      }
    })
  }
})