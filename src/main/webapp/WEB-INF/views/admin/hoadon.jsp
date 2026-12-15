<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@ taglib prefix="fn" uri="jakarta.tags.functions"%>
<!DOCTYPE html>
<html lang="vi">
<head><%@ include file="/WEB-INF/views/common/head.jspf" %><title>Quản lý hóa đơn – FastBox Admin</title></head>
<body>
<div class="admin">
  <%@ include file="/WEB-INF/views/common/adminNav.jspf" %>
  <main class="main">
    <div class="row">
      <div><h1>Quản lý hóa đơn</h1><p class="muted" style="margin:4px 0 0">${fn:length(list)} hóa đơn</p></div>
      <a class="btn btn-primary" href="${ctx}/order">+ Thêm hóa đơn (trang Order)</a>
    </div>
    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <form method="get" action="${ctx}/admin/hoadon" class="filters">
      <label class="field">Từ ngày<input type="date" name="tuNgay" value="${tuNgay}"></label>
      <label class="field">Đến ngày<input type="date" name="denNgay" value="${denNgay}"></label>
      <label class="field">Trạng thái
        <select name="trangThai">
          <option value="">Tất cả</option>
          <c:forEach var="s" items="${['Chưa thanh toán','Đã thanh toán','Đã hủy']}">
            <option ${s == trangThai ? 'selected' : ''}>${s}</option>
          </c:forEach>
        </select>
      </label>
      <input type="search" name="q" value="${fn:escapeXml(q)}" placeholder="Mã hóa đơn, tên nhân viên…" aria-label="Tìm hóa đơn" style="flex:1 1 220px">
      <button class="btn" type="submit">Lọc</button>
    </form>

    <div class="split">
      <section class="grow">
        <div class="table-box">
          <table style="min-width:820px">
            <thead><tr><th>Mã HĐ</th><th>Nhân viên lập</th><th>Bàn</th><th>Ngày tạo</th><th>Thanh toán lúc</th><th class="right">Tổng tiền</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>
            <tbody>
            <c:forEach var="h" items="${list}">
              <tr class="${chiTiet.maHD == h.maHD ? 'selected' : ''}">
                <td class="strong">#${h.maHD}</td>
                <td><c:out value="${h.tenNhanVien}"/></td>
                <td><c:out value="${empty h.soBan ? 'Mang đi' : h.soBan}"/></td>
                <td class="muted"><fmt:formatDate value="${h.ngayTao}" pattern="dd/MM HH:mm"/></td>
                <td class="muted"><c:choose><c:when test="${empty h.ngayThanhToan}">—</c:when><c:otherwise><fmt:formatDate value="${h.ngayThanhToan}" pattern="dd/MM HH:mm"/></c:otherwise></c:choose></td>
                <td class="right strong"><fmt:formatNumber value="${h.tongTien}" pattern="#,##0"/>đ</td>
                <td><span class="pill ${h.trangThaiHD == 'Đã thanh toán' ? 'pill-ok' : (h.trangThaiHD == 'Đã hủy' ? 'pill-gray' : 'pill-warn')}">${h.trangThaiHD}</span></td>
                <td><a class="btn btn-sm" href="${ctx}/admin/hoadon?id=${h.maHD}&tuNgay=${tuNgay}&denNgay=${denNgay}">Chi tiết</a></td>
              </tr>
            </c:forEach>
            <c:if test="${empty list}"><tr><td colspan="8" class="muted">Không có hóa đơn nào.</td></tr></c:if>
            </tbody>
          </table>
        </div>
      </section>

      <aside class="side">
        <c:choose>
          <c:when test="${empty chiTiet}">
            <div class="card muted">Chọn "Chi tiết" một hóa đơn để xem món, sửa, thanh toán, hủy hoặc xóa.</div>
          </c:when>
          <c:otherwise>
            <div class="card form-stack">
              <div class="row"><h2>Hóa đơn #${chiTiet.maHD}</h2>
                <span class="pill ${chiTiet.trangThaiHD == 'Đã thanh toán' ? 'pill-ok' : (chiTiet.trangThaiHD == 'Đã hủy' ? 'pill-gray' : 'pill-warn')}">${chiTiet.trangThaiHD}</span></div>
              <p class="muted" style="margin:0">Lập bởi <c:out value="${chiTiet.tenNhanVien}"/> · <fmt:formatDate value="${chiTiet.ngayTao}" pattern="dd/MM/yyyy HH:mm"/></p>
              <c:forEach var="ct" items="${chiTiet.chiTiet}">
                <div class="row" style="border-top:1px solid #F5F5F4; padding-top:8px; font-size:14px">
                  <span><b>${ct.soLuong}×</b> <c:out value="${ct.tenMon}"/>
                    <c:if test="${not empty ct.ghiChu}"><br><span class="muted"><c:out value="${ct.ghiChu}"/></span></c:if></span>
                  <span style="text-align:right"><fmt:formatNumber value="${ct.thanhTien}" pattern="#,##0"/>đ<br><span class="muted">${ct.trangThaiMon}</span></span>
                </div>
              </c:forEach>
              <div class="total"><span>Tổng tiền</span><span><fmt:formatNumber value="${chiTiet.tongTien}" pattern="#,##0"/>đ</span></div>

              <c:if test="${chiTiet.trangThaiHD == 'Chưa thanh toán'}">
                <form method="post" action="${ctx}/admin/hoadon" class="row">
                  <input type="hidden" name="action" value="soban"><input type="hidden" name="maHD" value="${chiTiet.maHD}">
                  <input type="text" name="soBan" value="${fn:escapeXml(chiTiet.soBan)}" maxlength="20" placeholder="Số bàn (trống = mang đi)" aria-label="Số bàn" style="flex:1">
                  <button class="btn" type="submit">Sửa</button>
                </form>
                <form method="post" action="${ctx}/admin/hoadon">
                  <input type="hidden" name="action" value="pay"><input type="hidden" name="maHD" value="${chiTiet.maHD}">
                  <button class="btn btn-primary btn-block" type="submit">Thanh toán</button>
                </form>
                <form method="post" action="${ctx}/admin/hoadon" data-confirm="Hủy hóa đơn #${chiTiet.maHD}? Tồn kho các món sẽ được hoàn lại.">
                  <input type="hidden" name="action" value="cancel"><input type="hidden" name="maHD" value="${chiTiet.maHD}">
                  <button class="btn btn-danger btn-block" type="submit">Hủy hóa đơn</button>
                </form>
              </c:if>
              <c:if test="${chiTiet.trangThaiHD == 'Đã hủy'}">
                <form method="post" action="${ctx}/admin/hoadon" data-confirm="Xóa vĩnh viễn hóa đơn #${chiTiet.maHD}?">
                  <input type="hidden" name="action" value="delete"><input type="hidden" name="maHD" value="${chiTiet.maHD}">
                  <button class="btn btn-danger btn-block" type="submit">Xóa hóa đơn</button>
                </form>
              </c:if>
            </div>
          </c:otherwise>
        </c:choose>
      </aside>
    </div>
  </main>
</div>
<script src="${ctx}/assets/js/app.js"></script>
</body>
</html>
