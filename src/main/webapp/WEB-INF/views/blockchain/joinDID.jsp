<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<html>
<jsp:include page="../common/header.jsp"></jsp:include>
<body>
<div style = "width:100%;"> <h1 style = "margin: 3px auto;width: 278px; "> TEST - JOIN DID </h1> </div>

<div style = "margin:12px;">
<ul class = "list-ul">
	<li>
		<span>  UserID : <input type="text" value = "id1234" id="user-id" class = "input-class"></span>
	</li>
	<li>
		<span> siteCode : <input type="text" value = "23235" id="site-code" class = "input-class"></span>
	</li>
	<li>
		<textarea name="public_key" id ="public-key" class = "textarea-class">
-----BEGIN EC PUBLIC KEY-----
MEAwEAYHKoZIzj0CAQYFK4EEAAEDLAAEA11m/X4xTL0TEbNgxdnpNgUYhbinAHdi
KizvC7zEE9HlaxL87a50V3Tw
-----END EC PUBLIC KEY-----</textarea>
	</li>
	<li>
		<span><input id="did-addon" type="button" value="DID 생성 요청" class="submit"></span>
	</li>
	<li></li>
	<li></li>
	<li>
		<span> DID : <input type="text" value = "" id="did-value" class = "input-class"></span>
		<span> VP DATA : <input type="text" value = "" id="vp-data" class = "input-class"></span>
	</li>
	<li>
		<span><input id="did-verify" type="button" value="DID 검증" class="submit"></span>
	</li>
</ul>

</div>
</body>
<jsp:include page="../common/footer.jsp"></jsp:include>
    