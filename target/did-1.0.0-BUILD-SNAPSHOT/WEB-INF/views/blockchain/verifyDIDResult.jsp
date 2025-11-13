<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<title>DID 검증 결과</title>

	<style>
	
	#table1 td, #table1 th{
	 padding:10px 30px;
	}
	#table1 table, #table1 td, #table1 th{
	 border:1px #000 solid;
	 border-collapse: collapse;
	}
	
	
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

<h1>DID 검증 결과</h1>

	<table id = "table1">
	
		<tr>
		
			<th>ID: </th>
			<td>${ID } </td>
		
		</tr>
	
		<tr>
		
			<th>signJwt: </th>
			<td width = "1000px" style="word-break:break-all;">${signJwt }</td>
		
		</tr>
	
		<tr>
		
			<th>contractJwt: </th>
			<td width = "1000px" style="word-break:break-all;">${contractResult } </td>
		
		</tr>
	
		<tr>
		
			<th>decoding: </th>
			<td width = "1000px" style="word-break:break-all;">${claims } </td>
		
		</tr>
		
		<tr>
		
			<th> 데이터 검증: </th>
			<td width = "1000px" style="word-break:break-all;">${veri } </td>
			
		</tr>
	
	</table>

</body>
</html>