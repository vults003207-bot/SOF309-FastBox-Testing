<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@ taglib prefix="fn" uri="jakarta.tags.functions"%>
<!DOCTYPE html>
<html lang="vi">
<head><%@ include file="/WEB-INF/views/common/head.jspf" %><title>Quản lý nhập hàng – FastBox Admin</title></head>
<body>
<div class="admin">
  <%@ include file="/WEB-INF/views/common/adminNav.jspf" %>
  <main class="main">
    <div><h1>Quản lý nhập hàng</h1>
      <p class="muted" style="margin:4px 0 0">Đặt món ăn về từ nhà cung cấp · lưu phiếu nhập sẽ tự cộng số lượng tồn kho</p></div>
    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <div class="split">
      <section class="grow">
        <c:choose>
          <%-- ===== Xem / sửa một phiếu nhập ===== --%>
          <c:when test="${not empty phieu}">
            <div class="card form-stack">
              <div class="row"><h2>Phiếu nhập #${phieu.maPN}</h2><a class="btn btn-sm" href="${ctx}/admin/nhaphang">+ Tạo phiếu mới</a></div>
              <form method="post" action="${ctx}/admin/nhaphang" class="form-stack">
                <input type="hidden" name="action" value="update"><input type="hidden" name="maPN" value="${phieu.maPN}">
                <div class="form-grid">
                  <label class="field">Nhà cung cấp *<input type="text" name="nhaCungCap" value="${fn:escapeXml(phieu.nhaCungCap)}" required maxlength="100"></label>
                  <label class="field">Ngày nhập *<input type="date" name="ngayNhap" value="<fmt:formatDate value='${phieu.ngayNhap}' pattern='yyyy-MM-dd'/>" required max="${homNay}"></label>
                </div>
                <label class="field">Ghi chú<input type="text" name="ghiChu" value="${fn:escapeXml(phieu.ghiChu)}" maxlength="200"></label>
                <button class="btn" type="submit" style="align-self:flex-start">Lưu thông tin phiếu</button>
              </form>
              <div class="table-box">
                <table>
                  <thead><tr><th>Món</th><th class="right">Số lượng</th><th class="right">Giá nhập</th><th>Hạn sử dụng</th><th class="right">Thành tiền</th></tr></thead>
                  <tbody>
                  <c:forEach var="ct" items="${phieu.chiTiet}">
                    <tr><td><c:out value="${ct.tenMon}"/></td><td class="right">${ct.soLuong}</td>
                      <td class="right"><fmt:formatNumber value="${ct.giaNhap}" pattern="#,##0"/>đ</td>
                      <td><fmt:formatDate value="${ct.hanSuDung}" pattern="dd/MM/yyyy"/></td>
                      <td class="right strong"><fmt:formatNumber value="${ct.thanhTien}" pattern="#,##0"/>đ</td></tr>
                  </c:forEach>
                  </tbody>
                </table>
              </div>
              <div class="total"><span>Tổng tiền nhập</span><span><fmt:formatNumber value="${phieu.tongTien}" pattern="#,##0"/>đ</span></div>
              <p class="muted" style="margin:0">Muốn sửa số lượng/món: xóa phiếu này rồi tạo phiếu mới (tồn kho được trừ lại khi xóa).</p>
            </div>
          </c:when>

          <%-- ===== Tạo phiếu nhập ===== --%>
          <c:otherwise>
            <form class="card form-stack" method="post" action="${ctx}/admin/nhaphang" novalidate>
              <h2>Tạo phiếu nhập</h2>
              <input type="hidden" name="action" value="create">
              <div class="form-grid">
                <label class="field">Nhà cung cấp *<input type="text" name="nhaCungCap" value="${fn:escapeXml(fNhaCungCap)}" required maxlength="100" placeholder="VD: Cơ sở Khô gà Ba Miền"></label>
                <label class="field">Ngày nhập *<input type="date" name="ngayNhap" value="${empty fNgayNhap ? homNay : fNgayNhap}" required max="${homNay}"></label>
              </div>
              <div class="table-box">
                <table style="min-width:640px">
                  <thead><tr><th>Món *</th><th>Số lượng *</th><th>Giá nhập (đ) *</th><th>Hạn sử dụng *</th><th class="right">Thành tiền</th><th><span style="position:absolute;left:-9999px">Xóa dòng</span></th></tr></thead>
                  <tbody id="lines"></tbody>
                </table>
              </div>
              <template id="lineTemplate">
                <tr>
                  <td><select name="maMon" required aria-label="Chọn món" style="width:100%">
                    <option value="">-- Chọn món --</option>
                    <c:forEach var="m" items="${monList}"><option value="${m.maMon}"><c:out value="${m.tenMon}"/> (tồn ${m.soLuongTon})</option></c:forEach>
                  </select></td>
                  <td><input type="number" name="soLuong" min="1" required aria-label="Số lượng" style="width:90px"></td>
                  <td><input type="number" name="giaNhap" min="0" step="500" required aria-label="Giá nhập" style="width:120px"></td>
                  <td><input type="date" name="hanSuDung" required aria-label="Hạn sử dụng"></td>
                  <td class="right strong line-total">0đ</td>
                  <td><button type="button" class="btn btn-sm btn-danger remove-line" aria-label="Xóa dòng">×</button></td>
                </tr>
              </template>
              <button type="button" id="addLine" class="btn" style="align-self:flex-start; border-style:dashed">+ Thêm mặt hàng</button>
              <label class="field">Ghi chú<input type="text" name="ghiChu" value="${fn:escapeXml(fGhiChu)}" maxlength="200" placeholder="VD: Nhập bổ sung cuối tuần"></label>
              <div class="row" style="border-top:1px solid #E7E5E4; padding-top:12px">
                <span style="font-size:20px; font-weight:800">Tổng tiền nhập: <span id="grandTotal" style="color:#9A3412">0đ</span></span>
                <button class="btn btn-primary" type="submit">Lưu phiếu nhập</button>
              </div>
            </form>
          </c:otherwise>
        </c:choose>
      </section>

      <aside class="side">
        <h2>Phiếu nhập gần đây</h2>
        <c:if test="${empty list}"><p class="muted">Chưa có phiếu nhập.</p></c:if>
        <c:forEach var="p" items="${list}">
          <article class="card form-stack" style="padding:14px 16px; gap:6px; ${phieu.maPN == p.maPN ? 'border-color:#C2410C' : ''}">
            <div class="row"><b>PN #${p.maPN}</b><span class="muted"><fmt:formatDate value="${p.ngayNhap}" pattern="dd/MM/yyyy"/></span></div>
            <span><c:out value="${p.nhaCungCap}"/></span>
            <div class="row"><span class="muted">${p.soMatHang} mặt hàng</span><b><fmt:formatNumber value="${p.tongTien}" pattern="#,##0"/>đ</b></div>
            <div class="actions">
              <a class="btn btn-sm" href="${ctx}/admin/nhaphang?id=${p.maPN}">Xem / Sửa</a>
              <form method="post" action="${ctx}/admin/nhaphang" data-confirm="Xóa phiếu nhập #${p.maPN}? Tồn kho sẽ bị trừ lại.">
                <input type="hidden" name="action" value="delete"><input type="hidden" name="maPN" value="${p.maPN}">
                <button class="btn btn-sm btn-danger" type="submit">Xóa</button>
              </form>
            </div>
          </article>
        </c:forEach>
        <c:if test="${not empty sapHet}">
          <div class="alert alert-warn"><b>Cần nhập thêm</b>
            <ul><c:forEach var="m" items="${sapHet}"><li><c:out value="${m.tenMon}"/>: <c:choose><c:when test="${m.soLuongTon == 0}">hết hàng</c:when><c:otherwise>còn ${m.soLuongTon}</c:otherwise></c:choose></li></c:forEach></ul>
          </div>
        </c:if>
      </aside>
    </div>
  </main>
</div>
<script src="${ctx}/assets/js/app.js"></script>
</body>
</html>
