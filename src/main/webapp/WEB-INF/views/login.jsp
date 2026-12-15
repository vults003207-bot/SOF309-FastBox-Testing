<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<!DOCTYPE html>
<html lang="vi">
<head><%@ include file="/WEB-INF/views/common/head.jspf" %><title>Đăng nhập – FastBox</title></head>
<body>
<div class="login">
  <section class="hero">
    <div class="brand" style="color:#fff"><span class="logo" style="background:#fff"><svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="#C2410C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M3 7h18l-1.5 12.5a2 2 0 0 1-2 1.5h-11a2 2 0 0 1-2-1.5L3 7z"/><path d="M8 7V5a4 4 0 0 1 8 0v2"/></svg></span> FastBox</div>
    <div>
      <h1>Hệ thống quản lý cửa hàng đồ ăn nhanh đóng gói</h1>
      <p>Khô gà, chân gà, măng, bánh mì sandwich, bánh bao và nước đóng chai — đặt món, chuẩn bị đơn và quản lý kho trên cùng một hệ thống.</p>
    </div>
    <p>Nhóm 4 · Dự án Java 1</p>
  </section>
  <section class="form-side">
    <form method="post" action="${pageContext.request.contextPath}/login" novalidate>
      <div>
        <h2 style="font-size:30px">Đăng nhập</h2>
        <p class="muted">Hệ thống tự chuyển đến trang theo vai trò của bạn.</p>
      </div>
      <%@ include file="/WEB-INF/views/common/flash.jspf" %>
      <label class="field">Tên đăng nhập
        <input type="text" name="username" value="<c:out value='${username}'/>" required maxlength="50" autofocus autocomplete="username">
      </label>
      <label class="field">Mật khẩu
        <input type="password" name="password" required maxlength="100" autocomplete="current-password">
      </label>
      <button type="submit" class="btn btn-primary btn-block" style="height:52px; font-size:16px">Đăng nhập</button>
      <p class="muted">Tài khoản mẫu (mật khẩu <b>123456</b>): admin · order01 · chuanbi01</p>
    </form>
  </section>
</div>
<script>
  // Kiểm tra phía client (Y4): không để trống
  document.querySelector('form').addEventListener('submit', function (e) {
    if (!this.checkValidity()) { e.preventDefault(); this.reportValidity(); }
  });
</script>
</body>
</html>
