const app = getApp();
Page({
  data: {
      oldPassword: '',
      password: '',
      confirmPassword: ''
  },
  onLoad: function() {
    const userInfo = wx.getStorageSync('userInfo')
    if (!userInfo) {
      wx.switchTab({
        url: '/pages/user/user',
      })
    }
  },
  onPasswordInput(e) {
      this.setData({
          password: e.detail.value,
      });
  },
  onConfirmPasswordInput(e) {
      this.setData({
          confirmPassword: e.detail.value,
      });
  },
  onOldPasswordInput(e) {
    this.setData({
      oldPassword: e.detail.value,
    });
  },
  onUpdateUserInfo() {
      const { oldPassword, password, confirmPassword } = this.data;
      // 简单的非空验证
      if (!oldPassword ||!password ||!confirmPassword) {
          wx.showToast({
              title: '请填写完整信息',
              icon: 'none',
              duration: 2000,
          });
          return;
      }
      // 密码一致性验证
      if (password!== confirmPassword) {
          wx.showToast({
              title: '两次密码不一致',
              icon: 'none',
              duration: 2000,
          });
          return;
      }
      const userInfo = wx.getStorageSync('userInfo')
      if (!userInfo) {
        wx.switchTab({
          url: '/pages/user/user',
        })
      }
      wx.request({
        url: app.globalData.url + '/user/updatePwd',
        method: 'POST',
        header: {
          'token': userInfo.data.token,
          'content-type': 'application/x-www-form-urlencoded'
        },
        data: this.data,
        success: function(res) {
          if (res.data.state == 200) {
            wx.showToast({
              title: '修改成功',
              icon: 'success',
              duration: 2000,
            });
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
});