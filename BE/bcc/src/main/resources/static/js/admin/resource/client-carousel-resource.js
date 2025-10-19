(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('clientCarouselResource', ['$resource', function($resource) {
        return $resource('/admin/api/client-carousel/:id', { id:'@id' }, {
            delete: { method: 'DELETE', url:'/admin/api/client-carousel/:id'},
            create: {
                method: 'POST',
                url: '/admin/api/client-carousel/',
                transformRequest:function (data)  {
                    var formData = new FormData();
                    var createData = angular.copy(data);
                    ["bannerImg"].forEach(function (imageName) {
                        if (data[imageName] && data[imageName] != "delete") {
                            if(Array.isArray(data[imageName])){
                                // 画像が新規に追加された場合
                                formData.append("file", data[imageName][0]);
                            }else{
                                // 編集・コピーの場合で既に登録されたファイルがあり、パスの情報を持っている場合
                                formData.append("file", new Blob([angular.toJson(data[imageName])], {type: "application/json"}));
                            }
                            // editDataからは画像の情報を削除する
                            delete createData[imageName];
                        }else{
                            // 画像が追加されず、nullの場合
                            createData[imageName] = "delete";
                            formData.append("file", new Blob([angular.toJson(null)], {type: "application/json"}));
                        }
                    });
                    formData.append("form", new Blob([angular.toJson(createData)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },

            getClientCarousel: {method: 'GET', url: '/admin/api/client-carousel/:id'},
            edit: {
                method: 'PUT',
                url: '/admin/api/client-carousel/:id',
                id: '@id',
                transformRequest: function (data) {
                    var formData = new FormData();
                    var editData = angular.copy(data);
                    ["bannerImg"].forEach(function (imageName) {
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
            updateDrag:{
                method: "POST",
                url:"api/client-carousel/shiftDisplayOrder/:id",
                id: "@id",
            }
        });
    }]);
})();