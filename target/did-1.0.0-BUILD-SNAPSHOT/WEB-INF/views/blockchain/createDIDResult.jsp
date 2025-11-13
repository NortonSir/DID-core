<%@ page language="java" contentType="text/html; charset=EUC-KR"
    pageEncoding="EUC-KR"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=EUC-KR">
<title>DID 생성 결과</title>


<style>

#table1 td, #table1 th {
 padding:10px 30px;
}

#table1 table, #table1 td, #table1 th {
 border:1px #000 solid;
 border-collapse: collapse;
}

<!-- -->
      p {
        font-size: 20px;
      }
      .a {
        text-indent: 2em;
      }
      .b {
        text-indent: -2em;
      }
      .c {
        text-indent: -2em;
        margin-left: 2em;
      }

</style>
</head>


<body>

	<h1>DID 생성 결과</h1>

		<table id = "table1">
		
			<tr>
			
				<th>DID:</th>
				<td> ${ID }</td>
			
			</tr>
		
		
			<tr>
			
				<th>발급자:</th>
				<td>${issuer }</td>
			
			</tr>
		
		
			<tr>
			
				<th>DID_Document:</th>
				
				<td>
			
				{<br>
					<p class = "a">typ: ${headerTyp },<br>
					<p class = "a">alg: ${headerAlg },<br>
				}, <br>
				{ <br>
					<p class = "a">@context: ${payloadContext }, <br>
					<p class = "a">id: ${payloadId }, <br>
					<p class = "a">publicKey: ${payloadPublicKey },<br>
					<p class = "a">authentication: ${payloadAuth }, <br>
					<p class = "a">iat: ${payloadIat }, <br>
					<p class = "a">name: ${payloadName }, <br>
					<p class = "a">iss: ${payloadIss }, <br>
				} 
					
				</td>
			
			</tr>
		
			<tr>
			
				<th> 블록번호: </th>
				<td> ${blocknum } </td>
			
			</tr>
		
			<tr>
			
				<th> 트랜잭션 해시: </th>
				<td> ${txhash } </td>
			
			</tr>
		
		</table>


</body>
</html>