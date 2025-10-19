(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('castlistResource', ['$resource', function($resource) {
        return $resource('/admin/api/castlist/:id', { id:'@id' }, {
            check: { method:'GET', url:'/admin/api/castlist/check/:urlCode', urlCode:'@urlCode' },
            getPage: { method:'GET', url:'/admin/api/castlist/:number/:size' },
            edit: {
                method:'POST',
                url:'/admin/api/castlist/:id',
                id:'@id',
                transformRequest: function (data) {
                    var formData = new FormData();
                    var editData = angular.copy(data);

                    // 画像ファイルの準備
                    ["castgenreImage", "headerImage", "ogImage"].forEach(function (imageName) {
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
            exist: { method:'POST', url:'/admin/api/castlist/exist' },
            reject: {
                method:'PUT',
                url:'/admin/api/castlist/reject/:id',
                id:'@id',
                headers: { 'Content-Type': undefined }
            },
            rank: { method:'GET', url:'/admin/api/castlist/rank' },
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
                url:'/admin/api/castlist/registcsv/:id',
                id:'@id',
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("file", data.csv);
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            }
        });
    }]);
})();