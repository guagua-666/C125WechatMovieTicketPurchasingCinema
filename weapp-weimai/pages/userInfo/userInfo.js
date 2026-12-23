const app = getApp();
Page({
  data: {
      name: '',
      phone: '',
      gender: 'male',
  },
  onLoad: function() {
    var _this = this;
    const userInfo = wx.getStorageSync('userInfo')
    if (userInfo) {
      wx.request({
        url: app.globalData.url + '/user/getUserInfo',
        method: 'GET',
        header: {
          'token': userInfo.data.token
        },
        success(res) {
          if (res.data.state == 200) {
            let user = res.data.data;
            console.log(user, "000")
            _this.setData({
              name: user.name,
              phone: user.phone,
              gender: user.gender,
            });
          }
        }
      })
    } else {
      wx.switchTab({
        url: '/pages/user/user',
      })
    }
  },
  onUsernameInput(e) {
      this.setData({
        name: e.detail.value,
      });
  },
  onPhoneInput(e) {
      this.setData({
          phone: e.detail.value,
      });
  },
  onGenderChange(e) {
      this.setData({
          gender: e.detail.value,
      });
  },
  onUpdateUserInfo() {
      const { name, phone, gender } = this.data;
      // 简单的非空验证
      if (!name ||!phone ||!gender) {
          wx.showToast({
              title: '请填写完整信息',
              icon: 'none',
              duration: 2000,
          });
          return;
      }
      // 手机号格式验证（简单示例，可根据实际需求完善）
      const phoneRegex = /^1[3-9]\d{9}$/;
      if (!phoneRegex.test(phone)) {
          wx.showToast({
              title: '手机号格式不正确',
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
        url: app.globalData.url + '/user/updateUserInfo',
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