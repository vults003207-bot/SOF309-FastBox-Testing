<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<!DOCTYPE html>
<html lang="vi">
<head><%@ include file="/WEB-INF/views/common/head.jspf" %><title>Có lỗi xảy ra</title></head>
<body>
<main class="page" style="max-width:640px; padding-top:80px">
  <h1>Có lỗi xảy ra (${pageContext.errorData.statusCode})</h1>
  <p class="muted">
    <c:choose>
      <c:when test="${pageContext.errorData.statusCode == 404}">Không tìm thấy trang bạn yêu cầu.</c:when>
      <c:when test="${pageContext.errorData.statusCode == 403}">Bạn không có quyền truy cập trang này.</c:when>
      <c:otherwise>Hệ thống gặp lỗi. Kiểm tra kết nối CSDL (DBContext) và thử lại.</c:otherwise>
    </c:choose>
  </p>
  <p><a class="btn btn-primary" href="${pageContext.request.contextPath}/login">Về trang chính</a></p>
</main>
</body>
</html>
