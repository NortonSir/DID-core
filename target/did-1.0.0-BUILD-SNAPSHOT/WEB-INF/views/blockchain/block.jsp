
<%@ page pageEncoding="UTF-8" contentType="text/html;charset=utf-8"%>

<html>
	<head>
		<title> did </title>
	</head>
	
	<body>
		<h1> did </h1>
		<form action="memberRegi.do" method="post">
			<p> 계정: <input type = "text" name = "ID" /></p>
			<p><input type = "submit" value = "확인" />
		</form>
		
	
ID: ${ID } <br>
signJwt: ${signJwt } <br>
contractJwt: ${contractResult }
	</body>
</html>

