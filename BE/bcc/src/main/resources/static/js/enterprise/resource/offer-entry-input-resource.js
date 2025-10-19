(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('offerEntryInputResource', ['$resource', function($resource) {
        return $resource('/enterprise/api//offer/entry/job-input/:id', { id:'@id' }, {
            getOfferInputPage: { method:'GET', url:'/enterprise/api/offer/entry/job-input/:obfuscatedJobId/:profileCode' },
            offerValidation: { method:'POST', url:'/enterprise/api/offer/entry/offer-validation' },
            edit: {
                method:'POST', 
                isArray:false, 
                url:'/enterprise/api/offer/entry/edit/:id', 
                id:'@id', 
                transformRequest: function (data) {
                    var formData = new FormData();

                    //HBLAB 20210209 change param
                    var editData = angular.copy(data.subscriber);
                    delete editData.preview1;
                    delete editData.preview2;

                    ["picture1", "picture2"].forEach(function (imageName) {
                        if (data.subscriber[imageName]) {
                            formData.append("file", data.subscriber[imageName]);
                        }
                        delete editData[imageName];
                    });

                    formData.append("moviefile", data.movie);

                    try{
                        formData.append("subscriber", new Blob([angular.toJson(editData)], {type: "application/json"}));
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

                            formData.append("subscriber", postData);
                        }
                        else if(e.name == "InvalidStateError"){
                            formData.append("subscriber", new Blob( [angular.toJson(editData)], {type : "application/json"}));
                        }
                        else{
                        }
                    }
                    return formData;
                }, 
                headers: { 'Content-Type': undefined }
            }
        });
    }])
})();
