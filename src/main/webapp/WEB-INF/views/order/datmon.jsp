<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@ taglib prefix="fn" uri="jakarta.tags.functions"%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="vi">
<head><%@ include file="/WEB-INF/views/common/head.jspf" %><title>Nhân viên Order – FastBox</title></head>
<body>
<header class="topbar">
  <div class="brand"><%@ include file="/WEB-INF/views/common/logo.jspf" %> FastBox <span class="pill pill-accent">Nhân viên Order</span></div>
  <div class="row" style="gap:16px">
    <span class="muted">Xin chào, <b style="color:#1C1B19"><c:out value="${sessionScope.user.fullName}"/></b></span>
    <a class="btn" href="${ctx}/logout">Đăng xuất</a>
  </div>
</header>

<div class="page">
  <%@ include file="/WEB-INF/views/common/flash.jspf" %>
  <div class="split">
    <!-- ===== Xem menu món ăn ===== -->
    <main class="grow">
      <div class="row">
        <h1>Menu món ăn</h1>
        <form method="get" action="${ctx}/order" class="filters">
          <input type="hidden" name="loai" value="${fn:escapeXml(loai)}">
          <input type="search" name="q" value="${fn:escapeXml(q)}" placeholder="Tìm món theo tên…" aria-label="Tìm món" maxlength="100" style="min-width:260px">
          <button class="btn" type="submit">Tìm</button>
        </form>
      </div>
      <div class="chips">
        <a class="chip ${empty loai ? 'on' : ''}" href="${ctx}/order">Tất cả</a>
        <c:forEach var="l" items="${loaiList}">
          <c:url var="u" value="/order"><c:param name="loai" value="${l}"/></c:url>
          <a class="chip ${l == loai ? 'on' : ''}" href="${u}"><c:out value="${l}"/></a>
        </c:forEach>
      </div>
      <c:if test="${empty menu}"><p class="muted">Không có món nào phù hợp.</p></c:if>
      <div class="menu-grid">
        <c:forEach var="m" items="${menu}">
          <%@ include file="/WEB-INF/views/common/thumbClass.jspf" %>
          <article class="dish">
            <div class="thumb ${tc} ${empty imgUrl ? '' : 'has-img'}" <c:if test="${not empty imgUrl}">style="background-image:url('${fn:escapeXml(imgUrl)}')" role="img" aria-label="${fn:escapeXml(m.tenMon)}"</c:if>><span><c:out value="${m.loaiMon}"/></span></div>
            <div class="body">
              <h3><c:out value="${m.tenMon}"/></h3>
              <div class="row">
                <span class="price"><fmt:formatNumber value="${m.donGia}" pattern="#,##0"/>đ</span>
                <c:choose>
                  <c:when test="${m.soLuongTon == 0}"><span class="pill pill-err">Hết hàng</span></c:when>
                  <c:when test="${m.soLuongTon <= 5}"><span class="pill pill-warn">Còn ${m.soLuongTon}</span></c:when>
                  <c:otherwise><span class="muted">Còn ${m.soLuongTon}</span></c:otherwise>
                </c:choose>
              </div>
              <form method="post" action="${ctx}/order">
                <input type="hidden" name="action" value="add">
                <input type="hidden" name="maMon" value="${m.maMon}">
                <input type="hidden" name="loai" value="${fn:escapeXml(loai)}">
                <c:choose>
                  <c:when test="${m.soLuongTon == 0}">
                    <button class="btn btn-block" type="button" disabled>Hết hàng</button>
                  </c:when>
                  <c:otherwise>
                    <input type="number" name="soLuong" value="1" min="1" max="${m.soLuongTon}" required aria-label="Số lượng">
                    <button class="btn btn-soft" type="submit" style="flex:1">+ Thêm</button>
                  </c:otherwise>
                </c:choose>
              </form>
            </div>
          </article>
        </c:forEach>
      </div>
    </main>

    <!-- ===== Hóa đơn đang lập (Đặt món) ===== -->
    <aside class="side">
      <div class="card form-stack">
        <div class="row"><h2>Hóa đơn mới</h2><span class="muted">${soMon} món</span></div>
        <c:if test="${empty cartItems}"><p class="muted">Chưa có món nào. Bấm "+ Thêm" ở menu.</p></c:if>
        <c:forEach var="it" items="${cartItems}">
          <div class="cart-line">
            <div class="row"><b style="font-size:14px"><c:out value="${it.monAn.tenMon}"/></b>
              <b><fmt:formatNumber value="${it.thanhTien}" pattern="#,##0"/>đ</b></div>
            <form method="post" action="${ctx}/order">
              <input type="hidden" name="action" value="update">
              <input type="hidden" name="maMon" value="${it.monAn.maMon}">
              <input type="number" name="soLuong" value="${it.soLuong}" min="0" max="${it.monAn.soLuongTon}" required aria-label="Số lượng">
              <input type="text" name="ghiChu" value="${fn:escapeXml(it.ghiChu)}" maxlength="200" placeholder="Ghi chú (hâm nóng, thêm túi…)" aria-label="Ghi chú">
              <button class="btn btn-sm" type="submit">Lưu</button>
            </form>
            <form method="post" action="${ctx}/order">
              <input type="hidden" name="action" value="remove">
              <input type="hidden" name="maMon" value="${it.monAn.maMon}">
              <button class="btn btn-sm btn-danger" type="submit">Bỏ món</button>
            </form>
          </div>
        </c:forEach>
        <div class="total"><span>Tổng tiền</span><span><fmt:formatNumber value="${tongTien}" pattern="#,##0"/>đ</span></div>

        <form id="checkoutForm" method="post" action="${ctx}/order" class="form-stack">
          <input type="hidden" name="action" value="checkout">
          <div class="seg" role="radiogroup" aria-label="Hình thức">
            <label><input type="radio" name="hinhThuc" value="taiCho" checked> Tại chỗ</label>
            <label><input type="radio" name="hinhThuc" value="mangDi"> Mang đi</label>
          </div>
          <label class="field">Số bàn
            <input type="text" name="soBan" maxlength="20" placeholder="VD: Bàn 5">
          </label>
          <button class="btn btn-primary btn-block" type="submit" style="height:50px; font-size:16px" ${empty cartItems ? 'disabled' : ''}>Đặt món &amp; gửi chuẩn bị</button>
        </form>
        <form method="post" action="${ctx}/order" data-confirm="Xóa toàn bộ món trong hóa đơn đang lập?">
          <input type="hidden" name="action" value="clear">
          <button class="btn btn-block" type="submit" ${empty cartItems ? 'disabled' : ''}>Hủy hóa đơn đang lập</button>
        </form>
      </div>

      <div class="card form-stack">
        <h2>Đơn của tôi hôm nay</h2>
        <c:if test="${empty donHomNay}"><p class="muted">Chưa có đơn nào.</p></c:if>
        <c:forEach var="h" items="${donHomNay}">
          <c:set var="xong" value="0"/>
          <c:forEach var="ct" items="${h.chiTiet}"><c:if test="${ct.trangThaiMon == 'Đã xong'}"><c:set var="xong" value="${xong + 1}"/></c:if></c:forEach>
          <div class="row" style="border-top:1px solid #F5F5F4; padding-top:10px">
            <div>
              <b>HD #${h.maHD}</b> · <c:out value="${empty h.soBan ? 'Mang đi' : h.soBan}"/><br>
              <span class="muted"><fmt:formatDate value="${h.ngayTao}" pattern="HH:mm"/> · <fmt:formatNumber value="${h.tongTien}" pattern="#,##0"/>đ</span>
            </div>
            <c:choose>
              <c:when test="${h.trangThaiHD == 'Đã hủy'}"><span class="pill pill-gray">Đã hủy</span></c:when>
              <c:when test="${xong == fn:length(h.chiTiet)}"><span class="pill pill-ok">Sẵn sàng giao</span></c:when>
              <c:otherwise><span class="pill pill-info">Đang chuẩn bị ${xong}/${fn:length(h.chiTiet)}</span></c:otherwise>
            </c:choose>
          </div>
        </c:forEach>
      </div>
    </aside>
  </div>
</div>
<script src="${ctx}/assets/js/app.js"></script>
</body>
</html>
