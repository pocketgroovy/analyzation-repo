(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('castMessageResource', ['$resource', function($resource) {
        return $resource('/enterprise/api/common_message/:id', { id:'@id', senderId: '@senderId', receiverId: '@receiverId' }, {
            getThread: {
                method: 'GET',
                isArray: true,
                url: '/enterprise/api/common-message/:senderId/:receiverId'
            },
            read: {
                method: 'PATCH',
                url:'/enterprise/api/common-message/read',
                params: {
                    messageIds: '@messageIds'
                },
                headers: { 'Content-Type': undefined }
            },
            edit: {
                method: 'POST',
                isArray: true,
                url: '/enterprise/api/common-message/:senderId/:receiverId',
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
                            let bb = new BlobBuilder();
                            bb.append([angular.toJson(editData)]);

                            let postData = bb.getBlob('application/json');

                            formData.append("message", postData);
                        } else if (e.name == "InvalidStateError") {
                            formData.append("message", new Blob( [angular.toJson(editData)], {type : "application/json"}));
                        } else {
                        }
                    }
                    return formData;
                }, 
                headers: { 'Content-Type': undefined }
            },
            sendMultiple: {
                method: 'POST',
                //isArray: true,
                url: '/enterprise/api/multiple-message/:senderId',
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