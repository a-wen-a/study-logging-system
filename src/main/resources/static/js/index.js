(function () {
  if (!API.getToken()) {
    location.replace('login.html');
    return;
  }

  var $ = function (id) { return document.getElementById(id); };

  var currentUser = null; // { userId, username }
  var logs = [];

  // ---------------- 通用提示 ----------------
  function toast(msg, type) {
    var wrap = $('toastWrap');
    var el = document.createElement('div');
    el.className = 'toast ' + (type || 'ok');
    el.textContent = msg;
    wrap.appendChild(el);
    requestAnimationFrame(function () { el.classList.add('show'); });
    setTimeout(function () {
      el.classList.remove('show');
      setTimeout(function () { el.remove(); }, 250);
    }, 2600);
  }

  function showAlert(id, msg, type) {
    var box = $(id);
    if (!msg) {
      box.className = 'alert';
      box.textContent = '';
      return;
    }
    box.className = 'alert alert-' + (type || 'error') + ' show';
    box.textContent = msg;
  }

  function escapeHtml(s) {
    return String(s).replace(/[&<>"']/g, function (c) {
      return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c];
    });
  }

  function todayStr() {
    var d = new Date();
    var p = function (n) { return String(n).padStart(2, '0'); };
    return d.getFullYear() + '-' + p(d.getMonth() + 1) + '-' + p(d.getDate());
  }

  // ---------------- 当前用户 ----------------
  async function loadUser() {
    try {
      var res = await API.get('/user');
      currentUser = res.data; // { userId, username }
      $('userName').textContent = currentUser.username;
      $('userChip').title = '用户 ID：' + currentUser.userId;
    } catch (err) {
      toast(err.message || '获取用户信息失败', 'err');
    }
  }

  // ---------------- 日志列表 ----------------
  function renderLogs() {
    var list = $('logList');
    $('logCount').textContent = logs.length ? '（共 ' + logs.length + ' 条）' : '';

    if (!logs.length) {
      list.innerHTML = '<div class="empty">还没有学习日志，先在上方添加一条吧～</div>';
      return;
    }

    list.innerHTML = logs.map(function (l) {
      return '' +
        '<div class="log-item">' +
          '<div>' +
            '<div class="meta">📅 ' + escapeHtml(l.date || '') + '</div>' +
            '<div class="content">' + escapeHtml(l.logging || '') + '</div>' +
          '</div>' +
          '<div class="actions">' +
            '<button class="btn btn-ghost btn-sm" data-action="edit" data-id="' + l.logId + '">编辑</button>' +
            '<button class="btn btn-danger btn-sm" data-action="delete" data-id="' + l.logId + '">删除</button>' +
          '</div>' +
        '</div>';
    }).join('');
  }

  async function loadLogs() {
    try {
      var res = await API.get('/studyLog');
      logs = Array.isArray(res.data) ? res.data : [];
      // 按日期倒序，同一天按 logId 倒序
      logs.sort(function (a, b) {
        return (b.date || '').localeCompare(a.date || '') || ((b.logId || 0) - (a.logId || 0));
      });
      renderLogs();
    } catch (err) {
      toast(err.message || '加载日志失败', 'err');
      logs = [];
      renderLogs();
    }
  }

  // ---------------- 新增日志 ----------------
  async function addLog() {
    showAlert('addAlert', '');
    var date = $('addDate').value;
    var content = $('addLog').value.trim();

    if (!date || !content) {
      showAlert('addAlert', '请填写学习日期和学习内容');
      return;
    }
    if (!currentUser) {
      showAlert('addAlert', '用户信息尚未加载完成，请稍后再试');
      return;
    }

    $('addBtn').disabled = true;
    try {
      // POST /studyLog  body: { userId, studyLog, studyTime }
      await API.post('/studyLog', {
        userId: currentUser.userId,
        studyLog: content,
        studyTime: date
      });
      $('addLog').value = '';
      toast('添加成功');
      await loadLogs();
    } catch (err) {
      showAlert('addAlert', err.message || '添加失败');
    } finally {
      $('addBtn').disabled = false;
    }
  }

  // ---------------- 编辑日志 ----------------
  function openEdit(item) {
    $('editId').value = item.logId;
    $('editDate').value = item.date || '';
    $('editLog').value = item.logging || '';
    $('editCard').style.display = 'block';
    $('editCard').scrollIntoView({ behavior: 'smooth', block: 'center' });
  }

  async function saveEdit() {
    var id = parseInt($('editId').value, 10);
    var date = $('editDate').value;
    var content = $('editLog').value.trim();

    if (!id || !date || !content) {
      toast('请填写完整的日期和内容', 'err');
      return;
    }

    $('saveEditBtn').disabled = true;
    try {
      // PUT /studyLog/LoggingAndDate  body: { id, studyLog, studyTime }
      await API.put('/studyLog/LoggingAndDate', {
        id: id,
        studyLog: content,
        studyTime: date
      });
      toast('修改成功');
      $('editCard').style.display = 'none';
      await loadLogs();
    } catch (err) {
      toast(err.message || '修改失败', 'err');
    } finally {
      $('saveEditBtn').disabled = false;
    }
  }

  // ---------------- 删除日志 ----------------
  async function deleteLog(id) {
    if (!confirm('确定要删除这条日志吗？')) return;
    try {
      await API.del('/studyLog/' + id);
      toast('删除成功');
      await loadLogs();
    } catch (err) {
      toast(err.message || '删除失败', 'err');
    }
  }

  // ---------------- 修改密码 ----------------
  async function changePassword() {
    showAlert('pwdAlert', '');
    var pwd = $('newPwd').value;
    var confirmPwd = $('confirmPwd').value;

    if (!pwd || !confirmPwd) {
      showAlert('pwdAlert', '请输入新密码并确认');
      return;
    }
    if (pwd.length < 6) {
      showAlert('pwdAlert', '新密码至少 6 位');
      return;
    }
    if (pwd !== confirmPwd) {
      showAlert('pwdAlert', '两次输入的密码不一致');
      return;
    }
    if (!currentUser) {
      showAlert('pwdAlert', '用户信息尚未加载完成');
      return;
    }

    $('pwdBtn').disabled = true;
    try {
      // POST /resetPassword  body: { username, password }
      await API.post('/resetPassword', { username: currentUser.username, password: pwd });
      $('newPwd').value = '';
      $('confirmPwd').value = '';
      showAlert('pwdAlert', '密码修改成功，请重新登录', 'success');
      toast('密码修改成功');
      setTimeout(function () {
        API.clearToken();
        location.replace('login.html');
      }, 1200);
    } catch (err) {
      showAlert('pwdAlert', err.message || '修改失败');
    } finally {
      $('pwdBtn').disabled = false;
    }
  }

  // ---------------- 事件绑定 ----------------
  document.addEventListener('DOMContentLoaded', function () {
    $('addDate').value = todayStr();

    $('logList').addEventListener('click', function (e) {
      var btn = e.target.closest('button[data-action]');
      if (!btn) return;
      var id = parseInt(btn.dataset.id, 10);
      if (btn.dataset.action === 'edit') {
        var item = logs.filter(function (l) { return l.logId === id; })[0];
        if (item) openEdit(item);
      } else if (btn.dataset.action === 'delete') {
        deleteLog(id);
      }
    });

    $('addBtn').addEventListener('click', addLog);
    $('saveEditBtn').addEventListener('click', saveEdit);
    $('cancelEditBtn').addEventListener('click', function () {
      $('editCard').style.display = 'none';
    });
    $('pwdBtn').addEventListener('click', changePassword);
    $('logoutBtn').addEventListener('click', function () {
      API.clearToken();
      location.replace('login.html');
    });

    loadUser().then(loadLogs);
  });
})();
