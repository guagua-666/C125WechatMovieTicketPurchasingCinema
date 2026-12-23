const app = getApp();
Page({
  data: {
      name: '',
      password: '',
      confirmPassword: '',
      phone: '',
      gender: 'male',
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
  onConfirmPasswordInput(e) {
      this.setData({
          confirmPassword: e.detail.value,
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
  onRegister() {
      const { name, password, confirmPassword, phone, gender } = this.data;
      // 简单的非空验证
      if (!name ||!password ||!confirmPassword ||!phone ||!gender) {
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
      // 此处可添加注册逻辑，如将数据发送到服务器
      console.log('注册信息：', { name, password, phone, gender });
      wx.request({
        url: app.globalData.url + '/user/register',
        method: 'POST',
        header: {
          'content-type': 'application/x-www-form-urlencoded'
        },
        data: this.data,
        success: function(res) {
          if (res.data.state == 200) {
            wx.showToast({
              title: '注册成功',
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
});