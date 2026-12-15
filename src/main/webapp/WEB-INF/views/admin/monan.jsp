<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@ taglib prefix="fn" uri="jakarta.tags.functions"%>
<!DOCTYPE html>
<html lang="vi">
<head><%@ include file="/WEB-INF/views/common/head.jspf" %><title>Quản lý món ăn – FastBox Admin</title></head>
<body>
<div class="admin">
  <%@ include file="/WEB-INF/views/common/adminNav.jspf" %>
  <main class="main">
    <div class="row">
      <div><h1>Quản lý món ăn</h1><p class="muted" style="margin:4px 0 0">${fn:length(list)} món</p></div>
      <a class="btn btn-primary" href="${ctx}/admin/monan#form">+ Thêm món ăn</a>
    </div>
    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <div class="split">
      <section class="grow">
        <form method="get" action="${ctx}/admin/monan" class="filters">
          <input type="search" name="q" value="${fn:escapeXml(q)}" placeholder="Tìm theo tên món…" aria-label="Tìm món" style="flex:1 1 240px">
          <select name="loai" aria-label="Lọc theo loại">
            <option value="">Tất cả loại</option>
            <c:forEach var="l" items="${loaiList}"><option value="${fn:escapeXml(l)}" ${l == loai ? 'selected' : ''}><c:out value="${l}"/></option></c:forEach>
          </select>
          <button class="btn" type="submit">Lọc</button>
        </form>
        <div class="table-box">
          <table style="min-width:820px">
            <thead><tr><th>Mã</th><th>Ảnh</th><th>Tên món</th><th>Loại</th><th class="right">Đơn giá</th><th>ĐVT</th><th>Tồn kho</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>
            <tbody>
            <c:forEach var="m" items="${list}">
              <tr class="${form.maMon == m.maMon ? 'selected' : ''}">
                <td class="muted">M<fmt:formatNumber value="${m.maMon}" pattern="000"/></td>
                <%@ include file="/WEB-INF/views/common/thumbClass.jspf" %>
                <td><c:if test="${not empty imgUrl}"><img class="mini-thumb" src="${fn:escapeXml(imgUrl)}" alt="" loading="lazy"></c:if></td>
                <td class="strong"><c:out value="${m.tenMon}"/></td>
                <td><c:out value="${m.loaiMon}"/></td>
                <td class="right strong"><fmt:formatNumber value="${m.donGia}" pattern="#,##0"/>đ</td>
                <td><c:out value="${m.donViTinh}"/></td>
                <td>
                  <c:choose>
                    <c:when test="${m.soLuongTon == 0}"><span class="pill pill-err">Hết hàng</span></c:when>
                    <c:when test="${m.soLuongTon <= 5}"><span class="pill pill-warn">${m.soLuongTon} · sắp hết</span></c:when>
                    <c:otherwise><b>${m.soLuongTon}</b></c:otherwise>
                  </c:choose>
                </td>
                <td><span class="pill ${m.trangThai ? 'pill-ok' : 'pill-gray'}">${m.trangThai ? 'Đang bán' : 'Ngừng bán'}</span></td>
                <td><div class="actions">
                  <a class="btn btn-sm" href="${ctx}/admin/monan?edit=${m.maMon}#form">Sửa</a>
                  <form method="post" action="${ctx}/admin/monan" data-confirm="Xóa món này? Nếu món đã có trong hóa đơn, hệ thống sẽ chuyển sang Ngừng bán.">
                    <input type="hidden" name="action" value="delete"><input type="hidden" name="maMon" value="${m.maMon}">
                    <button class="btn btn-sm btn-danger" type="submit">Xóa</button>
                  </form>
                </div></td>
              </tr>
            </c:forEach>
            <c:if test="${empty list}"><tr><td colspan="9" class="muted">Không có món nào.</td></tr></c:if>
            </tbody>
          </table>
        </div>
      </section>

      <aside class="side">
        <form id="form" class="card form-stack" method="post" action="${ctx}/admin/monan">
          <h2>${form.maMon > 0 ? 'Sửa món ăn' : 'Thêm món ăn'}</h2>
          <input type="hidden" name="action" value="save">
          <input type="hidden" name="maMon" value="${form.maMon > 0 ? form.maMon : 0}">
          <label class="field">Tên món *
            <input type="text" name="tenMon" value="${fn:escapeXml(form.tenMon)}" required maxlength="100" placeholder="VD: Khô gà lá chanh (hũ 200g)">
          </label>
          <label class="field">Loại món *
            <input type="text" name="loaiMon" value="${fn:escapeXml(form.loaiMon)}" required maxlength="50" list="dsLoai" placeholder="Chọn hoặc nhập loại mới">
            <datalist id="dsLoai"><c:forEach var="l" items="${loaiList}"><option value="${fn:escapeXml(l)}"></option></c:forEach></datalist>
          </label>
          <div class="form-grid">
            <label class="field">Đơn giá (đ) *
              <input type="number" name="donGia" value="${form.donGia}" required min="0" step="500" placeholder="VD: 65000">
            </label>
            <label class="field">Đơn vị tính *
              <input type="text" name="donViTinh" value="${fn:escapeXml(form.donViTinh)}" required maxlength="20" placeholder="Hũ, Túi, Chai…">
            </label>
          </div>
          <label class="field">Hình ảnh (không bắt buộc)
            <input type="text" name="hinhAnh" value="${fn:escapeXml(form.hinhAnh)}" maxlength="255" placeholder="assets/img/monan/ten-anh.jpg hoặc https://…">
            <span class="muted" style="font-weight:400;font-size:12px">Chép ảnh vào thư mục <b>src/main/webapp/assets/img/monan</b> rồi nhập đường dẫn như trên.</span>
          </label>
          <c:if test="${not empty form.hinhAnh}">
            <c:set var="m" value="${form}"/>
            <%@ include file="/WEB-INF/views/common/thumbClass.jspf" %>
            <img class="img-preview" src="${fn:escapeXml(imgUrl)}" alt="Ảnh hiện tại của món">
          </c:if>
          <label class="check"><input type="checkbox" name="trangThai" ${empty form || form.trangThai ? 'checked' : ''}> Đang bán</label>
          <c:if test="${form.maMon > 0}"><p class="muted" style="margin:0">Tồn kho hiện tại: <b>${form.soLuongTon}</b> (thay đổi qua Nhập hàng / Đặt món)</p></c:if>
          <div class="row">
            <button class="btn btn-primary" type="submit" style="flex:1">${form.maMon > 0 ? 'Lưu thay đổi' : 'Thêm món'}</button>
            <c:if test="${form.maMon > 0}"><a class="btn" href="${ctx}/admin/monan">Hủy</a></c:if>
          </div>
        </form>
      </aside>
    </div>
  </main>
</div>
<script src="${ctx}/assets/js/app.js"></script>
</body>
</html>
