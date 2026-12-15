<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@ taglib prefix="fn" uri="jakarta.tags.functions"%>
<!DOCTYPE html>
<html lang="vi">
<head><%@ include file="/WEB-INF/views/common/head.jspf" %><title>Quản lý nhân viên – FastBox Admin</title></head>
<body>
<div class="admin">
  <%@ include file="/WEB-INF/views/common/adminNav.jspf" %>
  <main class="main">
    <div class="row">
      <div><h1>Quản lý nhân viên</h1><p class="muted" style="margin:4px 0 0">${fn:length(list)} tài khoản</p></div>
      <form method="get" action="${ctx}/admin/nhanvien" class="filters">
        <input type="search" name="q" value="${fn:escapeXml(q)}" placeholder="Tìm theo tên, username…" aria-label="Tìm nhân viên" style="min-width:240px">
        <button class="btn" type="submit">Tìm</button>
      </form>
    </div>
    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <div class="split">
      <section class="grow">
        <div class="table-box">
          <table style="min-width:720px">
            <thead><tr><th>Mã</th><th>Họ tên</th><th>Username</th><th>Số điện thoại</th><th>Vai trò</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>
            <tbody>
            <c:forEach var="u" items="${list}">
              <tr class="${form.userId == u.userId ? 'selected' : ''}">
                <td class="muted">NV<fmt:formatNumber value="${u.userId}" pattern="00"/></td>
                <td class="strong"><c:out value="${u.fullName}"/></td>
                <td><c:out value="${u.username}"/></td>
                <td><c:out value="${u.phoneNumber}"/></td>
                <td><span class="pill ${u.role == 'ADMIN' ? 'pill-dark' : (u.role == 'ORDER' ? 'pill-accent' : 'pill-info')}">${u.roleName}</span></td>
                <td><span class="pill ${u.status ? 'pill-ok' : 'pill-err'}">${u.status ? 'Hoạt động' : 'Đã khóa'}</span></td>
                <td><div class="actions">
                  <a class="btn btn-sm" href="${ctx}/admin/nhanvien?edit=${u.userId}#form">Sửa</a>
                  <c:if test="${u.userId != sessionScope.user.userId}">
                    <form method="post" action="${ctx}/admin/nhanvien" data-confirm="${u.status ? 'Khóa' : 'Mở khóa'} tài khoản ${fn:escapeXml(u.username)}?">
                      <input type="hidden" name="action" value="${u.status ? 'lock' : 'unlock'}"><input type="hidden" name="userId" value="${u.userId}">
                      <button class="btn btn-sm ${u.status ? 'btn-danger' : ''}" type="submit">${u.status ? 'Khóa' : 'Mở khóa'}</button>
                    </form>
                  </c:if>
                </div></td>
              </tr>
            </c:forEach>
            </tbody>
          </table>
        </div>
        <p class="muted">Xóa nhân viên = khóa tài khoản, để giữ lịch sử hóa đơn và phiếu nhập họ đã lập.</p>
      </section>

      <aside class="side">
        <form id="form" class="card form-stack" method="post" action="${ctx}/admin/nhanvien">
          <h2>${form.userId > 0 ? 'Sửa nhân viên' : 'Thêm nhân viên'}</h2>
          <input type="hidden" name="action" value="save">
          <input type="hidden" name="userId" value="${form.userId > 0 ? form.userId : 0}">
          <label class="field">Họ tên *
            <input type="text" name="fullName" value="${fn:escapeXml(form.fullName)}" required maxlength="100" placeholder="VD: Lê Thị Hoa">
          </label>
          <label class="field">Tên đăng nhập *
            <input type="text" name="username" value="${fn:escapeXml(form.username)}" required pattern="[A-Za-z0-9_]{3,50}" title="3–50 ký tự: chữ không dấu, số, _" placeholder="VD: order03">
          </label>
          <label class="field">${form.userId > 0 ? 'Mật khẩu mới (để trống nếu không đổi)' : 'Mật khẩu *'}
            <input type="password" name="password" minlength="6" maxlength="100" ${form.userId > 0 ? '' : 'required'} autocomplete="new-password" placeholder="Tối thiểu 6 ký tự">
          </label>
          <label class="field">Số điện thoại
            <input type="tel" name="phoneNumber" value="${fn:escapeXml(form.phoneNumber)}" pattern="0[0-9]{9,10}" title="Bắt đầu bằng 0, 10–11 chữ số" placeholder="09xxxxxxxx">
          </label>
          <fieldset class="form-stack" style="border:0; margin:0; padding:0; gap:8px">
            <legend style="font-size:13px; font-weight:600; padding:0 0 6px">Vai trò *</legend>
            <label class="check"><input type="radio" name="role" value="ORDER" ${empty form.role || form.role == 'ORDER' ? 'checked' : ''}> Nhân viên Order</label>
            <label class="check"><input type="radio" name="role" value="CHUANBI" ${form.role == 'CHUANBI' ? 'checked' : ''}> Nhân viên chuẩn bị đơn</label>
            <label class="check"><input type="radio" name="role" value="ADMIN" ${form.role == 'ADMIN' ? 'checked' : ''}> Admin</label>
          </fieldset>
          <div class="row">
            <button class="btn btn-primary" type="submit" style="flex:1">${form.userId > 0 ? 'Lưu thay đổi' : 'Thêm nhân viên'}</button>
            <c:if test="${form.userId > 0}"><a class="btn" href="${ctx}/admin/nhanvien">Hủy</a></c:if>
          </div>
        </form>
      </aside>
    </div>
  </main>
</div>
<script src="${ctx}/assets/js/app.js"></script>
</body>
</html>
