(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('enterpriseTagsResource', ['$resource', function($resource) {
        return $resource('/enterprise/api/tag/:id', { id:'@id' }, {
            get: { method:'GET', url:'/enterprise/api/tag', isArray: true },
            getTag: { method:'GET', url:'/enterprise/api/tag/:id' },
            create: {
                method:'POST',
                url:'/enterprise/api/tag/:id',
                id:'@id',
                transformRequest: function (data) {
                    let formData = new FormData();
                    // 不用なデータを送信データから削除するため、データをコピー（画像ファイルは正しくコピーできない）
                    let editData = angular.copy(data);

                    // 画像ファイルの準備
                    ["mainImg"].forEach(function (imageName) {
                        if (data[imageName] && data[imageName] != "delete") {
                            if (Array.isArray(data[imageName])){
                                // 画像が新規に追加された場合
                                formData.append("file", data[imageName][0]);
                            } else {
                                // 編集・コピーの場合で既に登録されたファイルがあり、パスの情報を持っている場合
                                formData.append("file", new Blob([angular.toJson(data[imageName])], {type: "application/json"}));
                            }
                            // editDataからは画像の情報を削除する
                            delete editData[imageName];
                        } else {
                            // 画像が追加されず、nullの場合
                            editData[imageName] = "delete";
                            formData.append("file", new Blob([angular.toJson(null)], {type: "application/json"}));
                        }

                    });

                    formData.append("form", new Blob([angular.toJson(editData)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            edit: {
                method:'POST',
                url:'/enterprise/api/tag/edit/:id',
                id: '@id'
            },
            delete: {
                method: 'DELETE',
                url: '/enterprise/api/tag/:id',
                id: '@id'
            },
            validate: {
                method:'POST',
                isArray:false,
                url:'/enterprise/api/bundle/registcsv/validate',
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("file", data);
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            uploadCsv: {
                method:'POST',
                isArray: true,
                url:'/enterprise/api/tag/csv',
                transformRequest: function(data) {
                    let formData = new FormData();
                    formData.append("csv", data);
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            }
        });
    }]);
})();