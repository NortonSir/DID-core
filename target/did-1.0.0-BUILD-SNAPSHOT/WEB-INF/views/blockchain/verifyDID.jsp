<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>

<script src="http://code.jquery.com/jquery-3.5.1.js"></script>
<script>
	
	$(document).ready(function() {
	
	$('#loading').hide();
	$('#create').submit(function(){
	    $('#loading').show();
	    return true;
	    });
	});
	</script>
	
	
	<script type="text/javascript">
	
	function formCheck() {
		
		var checkKey = "${check}";

		  if(checkKey == null) {

		    alert("값을 입력해 주세요.");

		    checkKey.focus();

		    return false;

		  } else
			  return true;
		  }
	
	</script>




<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<title>DID 검증</title>
</head>


<body>

	<div id="loading" style="margin-left: 0px;">
	    <img src="resources/img/loading.gif">
	  <!--  <p>조회중입니다..잠시기다려주세요.</p> -->
	<!-- <img src="resources/img/Wedges.gif" alt="loading"> -->
	
	</div>

<!-- 
	<form action="verifydidresult" method="get">
		계정 : <input type="text" name="ID" style="width:200pt;height:18pt">
		 <input type="submit" value="DID 검증 요청" style="width:100pt;height:25pt;font-size:17px;">
	</form>
-->

	<form action="verifydidresult" method="get" onsubmit = "return formCheck();">
		계정 : <input type="text" name="ID" style="width:200pt;height:18pt">
		 <input type="submit" value="DID 검증 요청" style="width:100pt;height:25pt;font-size:17px;">
	</form>



	<h1> DID 검증 과정 </h1>
 
    <div style="width: 1500px; height: auto; overflow: hidden">
    <img src="resources/img/jsp_2.jpg" style="width: 1500px; height: auto;">
    
	</div>

</body>
</html>