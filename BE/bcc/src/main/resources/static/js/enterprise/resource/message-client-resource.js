(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('messageClientResource', ['$resource', function($resource) {
        return $resource('/enterprise/api/client/message/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/enterprise/api/client/message/:number/:size' },
            edit: {
                method:'POST', 
                isArray:false, 
                url:'/enterprise/api/client/message/:id', 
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
            }
        });
    }]);
})();