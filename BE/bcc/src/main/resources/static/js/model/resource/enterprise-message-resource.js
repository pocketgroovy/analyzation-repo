(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('enterpriseMessageResource', ['$resource', function($resource) {
        return $resource('/cast/api/enterprise/message/:id', { id:'@id', senderId: '@senderId', receiverId: '@receiverId' }, {
            getThread: {
                method: 'GET',
                isArray: true,
                url: '/cast/api/enterprise/message/:senderId/:receiverId'
            },
            read: {
                method: 'PATCH',
                url:'/cast/api/enterprise/message/read',
                params: {
                    messageIds: '@messageIds'
                },
                headers: { 'Content-Type': undefined }
            },
            edit: {
                method: 'POST',
                isArray: true,
                url: '/cast/api/enterprise/message/:senderId/:receiverId',
                transformRequest: function(data) {
                    let formData = new FormData();
                    let editData = angular.copy(data.body);

                    // Randomファイル名チェック
                    let filename = null;
                    if ('attached' in data.body && data.body.attached != null) {
                        if ('nameHasChanged' in data.body.attached && data.body.attached.nameHasChanged != null && data.body.attached.nameHasChanged) {
                            filename = data.body.attached.changedName;
                        }
                    }
                    formData.append("filename", filename);

                    ["attached"].forEach(function (imageName) {
                        if (data.body[imageName]) {
                            formData.append("file", data.body[imageName]);
                        }
                        delete editData[imageName];
                    });

                    try {
                        formData.append("message", new Blob([angular.toJson(editData)], {type: "application/json"}));
                    } catch(e) {
                        window.BlobBuilder = window.BlobBuilder || 
                                             window.WebKitBlobBuilder || 
                                             window.MozBlobBuilder || 
                                             window.MSBlobBuilder;
                        if (e.name == 'TypeError' && window.BlobBuilder) {
                            var bb = new BlobBuilder();
                            bb.append([angular.toJson(editData)]);

                            var postData = bb.getBlob('application/json');

                            formData.append("message", postData);
                        } else if (e.name == "InvalidStateError") {
                            formData.append("message", new Blob( [angular.toJson(editData)], {type : "application/json"}));
                        } else {
                        }
                    }
                    return formData;
                }, 
                headers: { 'Content-Type': undefined }
            }
        });
    }]);
})();