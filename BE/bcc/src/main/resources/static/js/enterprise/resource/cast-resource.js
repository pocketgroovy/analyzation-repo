(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('castResource', ['$resource', function($resource) {
        return $resource('/enterprise/api/cast/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/enterprise/api/cast/:number/:size' },
            edit: {
                method: 'POST',
                isArray: false,
                url: '/enterprise/api/cast/:id',
                id: '@id',
                transformRequest: function (data) {
                    let formData = new FormData();

                    // 不用なデータを送信データから削除するため、データをコピー（画像ファイルは正しくコピーできない）
                    let editData = angular.copy(data.cast);
                    let smallImages = data.cast.smallImages;
                    for(var i = 0;i < smallImages.length;i++){
                        let fileName = 'blob';
                        if (smallImages[i].name) {
                            fileName = smallImages[i].name;
                        }
                        formData.append("icons",smallImages[i],fileName);
                    }

                    // 画像ファイルの準備
                    ["bmsImageHash1", "image2", "image3", "image4"].forEach(function (imageName) {
                        if (data.cast[imageName] && data.cast[imageName] != "delete") {
                            if (data.cast[imageName] != null && typeof data.cast[imageName] == "object") {
                            	// 画像が新規に追加された場合
                                formData.append("file", data.cast[imageName][0]);
                            } else {
                                // 編集・コピーの場合で既に登録されたファイルがあり、パスの情報を持っている場合
                                formData.append("file", new Blob([angular.toJson(data.cast[imageName])], {type: "application/json"}));
                            }
                            delete editData[imageName];
                        } else {
                            // 画像が追加されず、nullの場合
                            editData[imageName] = "delete";
                            formData.append("file", new Blob([angular.toJson(null)], {type: "application/json"}));
                        }
                    });
                    formData.append("cast", new Blob([angular.toJson(editData)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            }
        });
    }])
    .factory('castDeleteResource', ['$resource', function($resource) {
        return $resource('/enterprise/api/cast/delete/:id', { id:'@id' }, {
            talentDelete: {
                method:'PUT',
                url:'/enterprise/api/cast/delete/:id',
                id:'@id',
                headers: { 'Content-Type': undefined }
            }
        });
    }]);
})();
