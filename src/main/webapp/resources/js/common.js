$(document).ready(function() {
	
	$("#did-addon").click(function(){
		
	 	var userID = $("#user-id").val();
		var siteCode = $("#site-code").val();
		var publicKey = $("#public-key").val();
		
		var postData = "userID=" + userID + "&siteCode=" + siteCode + "&publicKey=" + publicKey; 

        $.ajax({
            url: "./addon",
            method: "POST",
			data : postData,   
            dataType: "json",
            success: function (data) {
                console.log(data)
				$("#did-value").val(data.ID);
		
            },
			error: function(jqXHR, textStatus, errorThrown) {
			    console.log(jqXHR);
			    console.log(textStatus);
			    console.log(errorThrown);
			}
        })
	});
	
	
	$("#did-verify").click(function(){
		
	 	var did = $("#did-value").val();
		var siteCode = $("#site-code").val();
		var publicKey = $("#public-key").val();
		var vpData = $("#vp-data").val();
		
		var postData = "did=" + did + "&siteCode=" + siteCode + "&publicKey=" + publicKey + "&vpData=" + vpData; 

        $.ajax({
            url: "./verifyresult",
            method: "POST",
			data : postData,   
            dataType: "json",
            success: function (data) {
                console.log(data)
            },
			error: function(jqXHR, textStatus, errorThrown) {
			    console.log(jqXHR);
			    console.log(textStatus);
			    console.log(errorThrown);
			}
        })
	});
});