// ===== FastBox - kiểm tra dữ liệu phía client (Y4) & tiện ích nhỏ =====

// Hỏi xác nhận trước các thao tác xóa / hủy / khóa: <form data-confirm="...">
document.addEventListener('submit', function (e) {
  var msg = e.target.getAttribute('data-confirm');
  if (msg && !window.confirm(msg)) {
    e.preventDefault();
  }
});

// Đặt món: bắt buộc nhập số bàn khi chọn "Tại chỗ"
(function () {
  var form = document.getElementById('checkoutForm');
  if (!form) return;
  var soBan = form.querySelector('[name=soBan]');
  function sync() {
    var taiCho = form.querySelector('[name=hinhThuc]:checked').value === 'taiCho';
    soBan.required = taiCho;
    soBan.disabled = !taiCho;
  }
  form.querySelectorAll('[name=hinhThuc]').forEach(function (r) { r.addEventListener('change', sync); });
  sync();
})();

// Nhập hàng: thêm / xóa dòng mặt hàng, tính thành tiền & tổng
(function () {
  var body = document.getElementById('lines');
  if (!body) return;
  var tpl = document.getElementById('lineTemplate');
  var fmt = function (n) { return n.toLocaleString('vi-VN') + 'đ'; };

  function recalc() {
    var total = 0;
    body.querySelectorAll('tr').forEach(function (tr) {
      var sl = parseInt(tr.querySelector('[name=soLuong]').value, 10) || 0;
      var gia = parseInt((tr.querySelector('[name=giaNhap]').value || '').replace(/[.,]/g, ''), 10) || 0;
      tr.querySelector('.line-total').textContent = fmt(sl * gia);
      total += sl * gia;
    });
    document.getElementById('grandTotal').textContent = fmt(total);
  }
  function addLine() {
    body.appendChild(tpl.content.cloneNode(true));
    recalc();
  }
  document.getElementById('addLine').addEventListener('click', addLine);
  body.addEventListener('click', function (e) {
    if (e.target.classList.contains('remove-line')) {
      if (body.querySelectorAll('tr').length > 1) e.target.closest('tr').remove();
      recalc();
    }
  });
  body.addEventListener('input', recalc);

  // Hạn sử dụng phải sau ngày nhập
  var form = body.closest('form');
  form.addEventListener('submit', function (e) {
    var ngay = form.querySelector('[name=ngayNhap]').value;
    var ok = true;
    body.querySelectorAll('[name=hanSuDung]').forEach(function (h) {
      h.setCustomValidity('');
      if (ngay && h.value && h.value <= ngay) {
        h.setCustomValidity('Hạn sử dụng phải sau ngày nhập');
        ok = false;
      }
    });
    if (!ok || !form.checkValidity()) {
      e.preventDefault();
      form.reportValidity();
    }
  });
  addLine();
})();
