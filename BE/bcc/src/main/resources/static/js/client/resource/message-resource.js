(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('messageResource', ['$resource', function($resource) {
        return $resource('/client/api/message/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/client/api/message/:number/:size' },
            edit: {
                method:'POST', 
                isArray:false, 
                url:'/client/api/message/:id', 
                id:'@id', 
                transformRequest: function (data) {
                    var formData = new FormData();

                    var editData = angular.copy(data);
                    delete editData.preview;
                    
                    // Randomファイル名チェック
                    var filename = null;
                    if ('img' in data && data.img != null) {
	                    if ('nameHasChanged' in data.img && data.img.nameHasChanged != null && data.img.nameHasChanged) {
	                    		filename = data.img.changedName;
	                    }
                    }
                    formData.append("filename", filename);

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
                url:'/client/api/subscriber/updatefee/:id', 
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
                url:'/client/api/subscriber/payment/:id', 
                id:'@id'
            },
            getIncreaseRemunerationOpenFlag: {method:'GET', isArray: false ,url:'/client/api/subscriber/isopen/:id/:jobType'},
            getSubscriberVersion:{
                method:'GET',
                isArray: false,
                url:'/client/api/subscriber/version/:subscriberId'
            },
            getOfferVersion:{
                method:'GET',
                isArray: false,
                url:'/client/api/offer/version/:offerId'
            }
        });
    }])
    .factory('checkCancelJobResource',["$resource",function($resource){
        return $resource('/client/api/job/cancel/check',{}, {
            getPage: { method:'GET', url:'/client/api/job/cancel/check?jobId=:jobId&modelId=:modelId' },
        });
    }]);
})();