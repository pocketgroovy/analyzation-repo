(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.factory('offerMessageResource', ['$resource', function($resource) {
		return $resource('/admin/api/offer-message/:id', {id:'@id'}, {
			getPage: { method:'GET', url:'/admin//api/offer-message/model/:number/:size' },
	        edit: {
	            method:'POST', 
	            isArray:false, 
	            url:'/admin/api/offer-message/:id', 
	            id:'@id', 
	            transformRequest: function (data) {
	                var formData = new FormData();

	                var editData = angular.copy(data);
	                delete editData.preview;

	                ["img"].forEach(function (imageName) {
	                    if (data[imageName]) {
	                        formData.append("file", data[imageName]);
	                    }
	                    delete editData[imageName];
	                });

	                try{
	                    formData.append("message", new Blob([angular.toJson(editData)], {type: "application/json"}));
	                }
	                catch(e){
	                    window.BlobBuilder = window.BlobBuilder || 
	                                         window.WebKitBlobBuilder || 
	                                         window.MozBlobBuilder || 
	                                         window.MSBlobBuilder;
	                    if(e.name == 'TypeError' && window.BlobBuilder){
	                        var bb = new BlobBuilder();
	                        bb.append([angular.toJson(editData)]);

	                        var postData = bb.getBlob('application/json');

	                        formData.append("message", postData);
	                    }
	                    else if(e.name == "InvalidStateError"){
	                        formData.append("message", new Blob( [angular.toJson(editData)], {type : "application/json"}));
	                    }
	                    else{
	                    }
	                }
	                return formData;
	            }, 
	            headers: { 'Content-Type': undefined }
	        },
            updateFee: {
                method:'POST', 
                isArray:false, 
                url:'/admin/api/offer/updatefee/:id', 
                id:'@id', 
                transformRequest: function (data) {
                    var formData = new FormData();

                    var editData = angular.copy(data);
                    formData.append("addFee", new Blob( [angular.toJson(editData)], {type : "application/json"}));

                    return formData;
                }, 
                headers: { 'Content-Type': undefined }
            },
            getPaymentType: {
                method:'GET', 
                url:'/admin/api/offer/payment/:id', 
                id:'@id'
            }
		});
	}]);
})();