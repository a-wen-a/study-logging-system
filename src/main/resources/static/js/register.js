(function () {
  document.addEventListener('DOMContentLoaded', function () {
    var form = document.getElementById('registerForm');
    var alertBox = document.getElementById('alert');
    var btn = document.getElementById('submitBtn');

    function showError(msg) {
      alertBox.className = 'alert alert-error show';
      alertBox.textContent = msg;
    }

    form.addEventListener('submit', async function (e) {
      e.preventDefault();
      alertBox.className = 'alert';

      var username = document.getElementById('username').value.trim();
      var password = document.getElementById('password').value;
      var confirmPwd = document.getElementById('confirm').value;

      if (!username || !password) {
        showError('请输入用户名和密码');
        return;
      }
      if (password.length < 6) {
        showError('密码至少 6 位');
        return;
      }
      if (password !== confirmPwd) {
        showError('两次输入的密码不一致');
        return;
      }

      btn.disabled = true;
      btn.textContent = '提交中…';
      try {
        // POST /register  body: { username, password }
        await API.post('/register', { username: username, password: password }, false);
        alertBox.className = 'alert alert-success show';
        alertBox.textContent = '注册成功，正在跳转到登录页…';
        setTimeout(function () { location.replace('login.html'); }, 1000);
      } catch (err) {
        showError(err.message || '注册失败');
      } finally {
        btn.disabled = false;
        btn.textContent = '注册';
      }
    });
  });
})();
