(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('genreResource', ['$resource', function($resource) {
        return $resource('/admin/api/genre/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/admin/api/genre/:number/:size' },
            create: {
                method:'POST',
                url:'/admin/api/genre/:id',
                id:'@id',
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
            edit: { method:'POST', url:'/admin/api/genre/edit/:id' },
            validate: {
                method:'POST',
                isArray:false,
                url:'/admin/api/bundle/registcsv/validate',
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("file", data);
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            registCsv: {
                method:'POST',
                isArray:false,
                url:'/admin/api/genre/registcsv/:id',
                id:'@id',
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("file", data.csv);
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            getProductionList: {
                method:'GET',
                isArray:true,
                url:'/admin/api/tag/production/list'
            },
            getTag: {
                method:'GET',
                url:'/admin/api/genretag/:id'
            }
        });
    }]);
})();