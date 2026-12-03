(function () {
  // 已有 token 时直接进功能页（token 失效时 index 会再跳回来）
  if (API.getToken()) {
    location.replace('index.html');
    return;
  }

  document.addEventListener('DOMContentLoaded', function () {
    var form = document.getElementById('loginForm');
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

      if (!username || !password) {
        showError('请输入用户名和密码');
        return;
      }

      btn.disabled = true;
      btn.textContent = '登录中…';
      try {
        // POST /login  body: { username, password }  ->  data 为 token
        var res = await API.post('/login', { username: username, password: password }, false);
        API.setToken(res.data);
        location.replace('index.html');
      } catch (err) {
        showError(err.message || '登录失败');
      } finally {
        btn.disabled = false;
        btn.textContent = '登录';
      }
    });
  });
})();
