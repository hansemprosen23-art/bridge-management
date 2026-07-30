// ===== 动态表格：新增构件行 =====
// 克隆最后一行并清空内容，避免把上一行的数据和图片预览带到新行。
document.addEventListener('click', event => {
  if (!event.target.matches('[data-add-row]')) return;
  const table = document.querySelector('#itemsTable tbody');
  if (!table || !table.rows.length) return;
  const clone = table.rows[table.rows.length - 1].cloneNode(true);
  clone.querySelectorAll('input').forEach(input => {
    if (input.type === 'checkbox') {
      input.checked = false;
      input.value = String(table.rows.length);
    } else if (input.name === 'item_no[]' || input.name === 'item_no') {
      input.value = String(table.rows.length + 1);
    } else {
      input.value = '';
    }
  });
  // 重置行内下拉框（如“选择本检查已上传图片”）
  clone.querySelectorAll('select').forEach(select => {
    select.selectedIndex = 0;
  });
  // 清空克隆出来的图片预览与删除链接，防止误删上一行的附件
  clone.querySelectorAll('.photo-preview-list').forEach(list => {
    list.innerHTML = '';
  });
  clone.querySelectorAll('[data-delete-url]').forEach(btn => {
    btn.dataset.deleteUrl = '';
    btn.setAttribute('href', '#');
  });
  table.appendChild(clone);
});

// ===== 防止表单重复提交 =====
// 原生校验通过、真正进入提交流程后才禁用按钮，避免用户双击产生重复记录。
document.addEventListener('submit', event => {
  const form = event.target;
  if (!(form instanceof HTMLFormElement)) return;
  form.querySelectorAll('button[type="submit"], input[type="submit"]').forEach(button => {
    if (button.tagName === 'BUTTON' && !button.dataset.originalText) {
      button.dataset.originalText = button.textContent.trim();
      const icon = button.querySelector('i.bi');
      button.textContent = '';
      if (icon) button.appendChild(icon);
      button.append('提交中…');
    }
    button.disabled = true;
  });
});

// ===== 按钮/链接按文案自动配图标（Bootstrap Icons） =====
const BUTTON_ICONS = {
  '删除': 'bi-trash3',
  '返回': 'bi-arrow-left',
  '返回登录': 'bi-box-arrow-in-right',
  '打印': 'bi-printer',
  '检查附件': 'bi-images',
  '附件管理': 'bi-paperclip',
  '新增桥梁': 'bi-plus-lg',
  '新增用户': 'bi-person-plus',
  '增加一行': 'bi-plus-lg',
  '保存': 'bi-check-lg',
  '上传图片': 'bi-cloud-arrow-up',
  '退出': 'bi-box-arrow-right',
  '详情': 'bi-eye',
  '打开': 'bi-box-arrow-up-right',
  '编辑': 'bi-pencil',
  '编辑档案': 'bi-pencil',
  '编辑卡片': 'bi-pencil',
  '登录': 'bi-box-arrow-in-right',
  '注册': 'bi-person-plus',
  '注册只读查看者账号': 'bi-person-plus',
  '查询': 'bi-search',
  '查看原图': 'bi-arrows-fullscreen',
  '查看卡片': 'bi-card-text',
  '查看全部': 'bi-arrow-right-circle',
  '关联图片': 'bi-link-45deg'
};

const ALERT_ICONS = {
  'alert-success': 'bi-check-circle-fill',
  'alert-danger': 'bi-exclamation-triangle-fill',
  'alert-warning': 'bi-exclamation-circle-fill',
  'alert-info': 'bi-info-circle-fill'
};

document.addEventListener('DOMContentLoaded', () => {
  // 按钮图标：只在尚未包含图标时前置，不改动任何行为
  document.querySelectorAll('.btn').forEach(btn => {
    if (btn.querySelector('i.bi')) return;
    const icon = BUTTON_ICONS[btn.textContent.trim()];
    if (!icon) return;
    const i = document.createElement('i');
    i.className = 'bi ' + icon;
    btn.prepend(i);
  });

  // 闪现消息图标 + 5 秒后自动淡出
  document.querySelectorAll('main > .alert').forEach(alert => {
    const iconName = Object.keys(ALERT_ICONS).find(cls => alert.classList.contains(cls));
    if (iconName && !alert.querySelector('i.bi')) {
      const i = document.createElement('i');
      i.className = 'bi ' + ALERT_ICONS[iconName];
      alert.prepend(i);
    }
    window.setTimeout(() => {
      alert.style.transition = 'opacity .4s ease';
      alert.style.opacity = '0';
      window.setTimeout(() => alert.remove(), 450);
    }, 5000);
  });

  // ===== 高亮当前导航项 =====
  const path = window.location.pathname;
  document.querySelectorAll('.navbar .nav-link').forEach(link => {
    const href = link.getAttribute('href');
    if (href && href !== '/' && path.startsWith(href)) {
      link.classList.add('active');
    }
  });
});
