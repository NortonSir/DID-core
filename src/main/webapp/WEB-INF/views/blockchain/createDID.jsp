<%@ page language="java" contentType="text/html; charset=EUC-KR"
    pageEncoding="EUC-KR"%>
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

<style>
#loading {
  	width: 100%;
  	height: 100%;
  	top: 0;
  	left: 0;
  	position: fixed;
  	display: block;
  	opacity: 0.6;
  	background: #e4e4e4;
  	z-index: 99;
  	text-align: center;
  }



  #loading > img {
  	position: absolute;
  	top: 50%;
  	left: 50%;
  	z-index: 100;
  }
   #loading > p {
    	position: absolute;
    	top: 57%;
    	left: 43%;
    	z-index: 101;
    }
    
 </style>


<meta http-equiv="Content-Type" content="text/html; charset=EUC-KR">
<title>DID 생성</title>

</head>


<body>





    


<div id="loading" style="margin-left: 0px;">

    <img src="resources/img/loading.gif">
<!--  <p>생성중입니다..잠시기다려주세요.</p> -->
<!-- <img src="resources/img/Wedges.gif" alt="loading"> -->

</div>
    <form id = "create" method="post" action="createDIDResult">
<input type="submit" value="DID 생성 요청" style="width:125pt;height:35pt;font-size:22px;">

</form> 

<h1> DID 생성 과정</h1>
     
     
    <div style="width: 1500px; height: auto; overflow: hidden">
    <img src="resources/img/jsp_1.jpg" style="width: 1500px; height: auto;">
    
 
</div>

</body>
</html>