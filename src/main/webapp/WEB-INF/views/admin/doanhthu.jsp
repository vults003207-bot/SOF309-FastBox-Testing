<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<!DOCTYPE html>
<html lang="vi">
<head><%@ include file="/WEB-INF/views/common/head.jspf" %><title>Quản lý doanh thu – FastBox Admin</title></head>
<body>
<div class="admin">
  <%@ include file="/WEB-INF/views/common/adminNav.jspf" %>
  <main class="main">
    <div class="row" style="align-items:end">
      <div><h1>Quản lý doanh thu</h1><p class="muted" style="margin:4px 0 0">Tính từ hóa đơn đã thanh toán và phiếu nhập hàng</p></div>
      <form method="get" action="${ctx}/admin/doanhthu" class="filters">
        <label class="field">Từ ngày<input type="date" name="tuNgay" value="${tuNgay}" required></label>
        <label class="field">Đến ngày<input type="date" name="denNgay" value="${denNgay}" required></label>
        <label class="field">Thống kê theo
          <select name="kieu">
            <option value="ngay" ${kieu == 'ngay' ? 'selected' : ''}>Ngày</option>
            <option value="thang" ${kieu == 'thang' ? 'selected' : ''}>Tháng</option>
            <option value="nam" ${kieu == 'nam' ? 'selected' : ''}>Năm</option>
          </select>
        </label>
        <button class="btn btn-primary" type="submit">Thống kê</button>
      </form>
    </div>
    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <div class="kpis">
      <div class="kpi"><span class="muted">Doanh thu</span><b><fmt:formatNumber value="${doanhThu}" pattern="#,##0"/>đ</b><span class="muted">${soHD} hóa đơn đã thanh toán</span></div>
      <div class="kpi"><span class="muted">Chi phí nhập hàng</span><b><fmt:formatNumber value="${chiPhi}" pattern="#,##0"/>đ</b><span class="muted">Tổng các phiếu nhập trong kỳ</span></div>
      <div class="kpi"><span class="muted">Lợi nhuận gộp</span><b style="color:${loiNhuan < 0 ? '#B91C1C' : '#166534'}"><fmt:formatNumber value="${loiNhuan}" pattern="#,##0"/>đ</b><span class="muted">Doanh thu trừ chi phí nhập</span></div>
      <div class="kpi"><span class="muted">Giá trị TB / hóa đơn</span><b style="color:#9A3412"><fmt:formatNumber value="${trungBinh}" pattern="#,##0"/>đ</b><span class="muted">Trong khoảng đã chọn</span></div>
    </div>

    <div class="split">
      <section class="grow card">
        <div class="row"><h2>Doanh thu theo ${kieu == 'nam' ? 'năm' : (kieu == 'thang' ? 'tháng' : 'ngày')}</h2><span class="muted">đồng</span></div>
        <c:choose>
          <c:when test="${empty theoKy}"><p class="muted">Chưa có doanh thu trong khoảng thời gian này.</p></c:when>
          <c:otherwise>
            <div class="bars" role="img" aria-label="Biểu đồ cột doanh thu theo kỳ">
              <c:forEach var="d" items="${theoKy}">
                <div class="bar"><small><fmt:formatNumber value="${d.giaTri / 1000}" pattern="#,##0"/>k</small><div class="col" style="height:${d.phanTram * 0.85}%"></div></div>
              </c:forEach>
            </div>
            <div class="bar-labels"><c:forEach var="d" items="${theoKy}"><span>${d.nhan}</span></c:forEach></div>
            <div class="table-box">
              <table><thead><tr><th>Kỳ</th><th class="right">Số hóa đơn</th><th class="right">Doanh thu</th></tr></thead>
                <tbody><c:forEach var="d" items="${theoKy}"><tr><td>${d.nhan}</td><td class="right">${d.soLuong}</td><td class="right strong"><fmt:formatNumber value="${d.giaTri}" pattern="#,##0"/>đ</td></tr></c:forEach></tbody>
              </table>
            </div>
          </c:otherwise>
        </c:choose>
      </section>

      <aside class="side card">
        <h2>Top 5 món bán chạy</h2>
        <c:if test="${empty topMon}"><p class="muted">Chưa có dữ liệu.</p></c:if>
        <c:forEach var="t" items="${topMon}">
          <div class="form-stack" style="gap:6px">
            <div class="row" style="font-size:14px"><span><c:out value="${t.nhan}"/></span><b>${t.soLuong} đã bán</b></div>
            <div class="hbar"><div style="width:${t.phanTram}%"></div></div>
          </div>
        </c:forEach>
      </aside>
    </div>
  </main>
</div>
<script src="${ctx}/assets/js/app.js"></script>
</body>
</html>
