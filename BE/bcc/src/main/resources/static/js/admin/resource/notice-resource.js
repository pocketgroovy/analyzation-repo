(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('noticeResource', ['$resource', function($resource) {
        return $resource('/admin/api/notice/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/admin/api/notice/:number/:size' },
            create: {
                method:'POST', 
                url:'/admin/api/notice',
                transformRequest: function (data) {
                    var formData = new FormData();

                    // 不用なデータを送信データから削除するため、データをコピー（画像ファイルは正しくコピーできない）
                    var editData = angular.copy(data);

                    // 画像ファイルの準備
                    ["mainImg"].forEach(function (imageName) {
                        if (data[imageName] && data[imageName] != "delete") {
                            if(Array.isArray(data[imageName])){
                                // 画像が新規に追加された場合
                                formData.append("file", data[imageName][0]);
                            }else{
                                // 編集・コピーの場合で既に登録されたファイルがあり、パスの情報を持っている場合
                                formData.append("file", new Blob([angular.toJson(data[imageName])], {type: "application/json"}));
                            }
                            // editDataからは画像の情報を削除する
                            delete editData[imageName];
                        }else{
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
            editData: {
                method:'POST',
                url:'/admin/api/notice/edit/:id',
                id:'@id',
                transformRequest: function (data) {
                    var formData = new FormData();

                    // 不用なデータを送信データから削除するため、データをコピー（画像ファイルは正しくコピーできない）
                    var editData = angular.copy(data.notice);

                    // 画像ファイルの準備
                    ["mainImg"].forEach(function (imageName) {
                        if (data.notice[imageName] && data.notice[imageName] != "delete") {
                            if(Array.isArray(data.notice[imageName])){
                                // 画像が新規に追加された場合
                                formData.append("file", data.notice[imageName][0]);
                            }else{
                                // 編集・コピーの場合で既に登録されたファイルがあり、パスの情報を持っている場合
                                formData.append("file", new Blob([angular.toJson(data.notice[imageName])], {type: "application/json"}));
                            }
                            // editDataからは画像の情報を削除する
                            delete editData[imageName];
                        }else{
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
                method:'PUT',
                url:'/admin/api/notice/edit/:id',
                id:'@id',
                params: {
                    userType: '@userType'
                },
                headers: { 'Content-Type': undefined }
            },
            delete: {method:'PUT', url:'/admin/api/notice/delete/:id', id:'@id'}
        });
    }]);
})();