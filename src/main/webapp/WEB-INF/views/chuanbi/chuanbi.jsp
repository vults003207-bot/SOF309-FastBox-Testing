<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="vi">
<head><%@ include file="/WEB-INF/views/common/head.jspf" %>
  <meta http-equiv="refresh" content="30">
  <title>Chuẩn bị đơn – FastBox</title></head>
<body>
<header class="topbar">
  <div class="brand"><%@ include file="/WEB-INF/views/common/logo.jspf" %> FastBox <span class="pill pill-info">Nhân viên chuẩn bị đơn</span></div>
  <div class="row" style="gap:16px">
    <span class="muted">Tự làm mới mỗi 30 giây</span>
    <span class="muted">Xin chào, <b style="color:#1C1B19"><c:out value="${sessionScope.user.fullName}"/></b></span>
    <a class="btn" href="${ctx}/logout">Đăng xuất</a>
  </div>
</header>

<div class="page">
  <div class="row">
    <h1>Hóa đơn cần chuẩn bị</h1>
    <p class="muted" style="margin:0">Hâm nóng · lấy hàng · đóng gói, rồi cập nhật trạng thái từng món</p>
  </div>
  <%@ include file="/WEB-INF/views/common/flash.jspf" %>
  <c:if test="${empty dsHoaDon}"><p class="card muted">Hiện không có đơn nào cần chuẩn bị.</p></c:if>

  <div class="board">
    <c:forEach var="h" items="${dsHoaDon}">
      <article class="order-card">
        <div class="row">
          <b style="font-size:17px">HD #${h.maHD}</b>
          <span class="muted"><c:out value="${empty h.soBan ? 'Mang đi' : h.soBan}"/> · <fmt:formatDate value="${h.ngayTao}" pattern="HH:mm"/></span>
        </div>
        <div>
          <c:forEach var="ct" items="${h.chiTiet}">
            <div class="item-line">
              <div>
                <b>${ct.soLuong}×</b> <c:out value="${ct.tenMon}"/>
                <c:if test="${not empty ct.ghiChu}"><br><span class="pill pill-warn"><c:out value="${ct.ghiChu}"/></span></c:if>
              </div>
              <c:choose>
                <c:when test="${ct.trangThaiMon == 'Chờ chuẩn bị'}">
                  <form method="post" action="${ctx}/chuanbi">
                    <input type="hidden" name="maCTHD" value="${ct.maCTHD}">
                    <input type="hidden" name="trangThai" value="Đang chuẩn bị">
                    <button class="btn btn-sm btn-dark" type="submit">Bắt đầu</button>
                  </form>
                </c:when>
                <c:when test="${ct.trangThaiMon == 'Đang chuẩn bị'}">
                  <form method="post" action="${ctx}/chuanbi">
                    <input type="hidden" name="maCTHD" value="${ct.maCTHD}">
                    <input type="hidden" name="trangThai" value="Đã xong">
                    <button class="btn btn-sm btn-primary" type="submit">Đã xong</button>
                  </form>
                </c:when>
                <c:otherwise><span class="pill pill-ok">Đã xong</span></c:otherwise>
              </c:choose>
            </div>
          </c:forEach>
        </div>
        <form method="post" action="${ctx}/chuanbi" data-confirm="Đánh dấu tất cả món của HD #${h.maHD} là Đã xong?">
          <input type="hidden" name="action" value="caDon">
          <input type="hidden" name="maHD" value="${h.maHD}">
          <input type="hidden" name="trangThai" value="Đã xong">
          <button class="btn btn-block" type="submit">Hoàn thành cả đơn</button>
        </form>
      </article>
    </c:forEach>
  </div>
</div>
<script src="${ctx}/assets/js/app.js"></script>
</body>
</html>
