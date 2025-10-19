(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('jobTemplateResource', ['$resource', function($resource) {
        return $resource('/admin/api/job/:id', { id:'@id' }, {
            get: {
                method:'GET', 
                url:'/admin/api/job-template/get/:id'
            },
            add: {
                method:'POST', 
                url:'/admin/api/job-template/register', 
                transformRequest: function (data) {    
                    var formData = new FormData();

                    // 画像ファイル準備
                    ["mainImg"].forEach(function (imageName) {
                        if (data[imageName] && data[imageName] != "delete") {
                            if(Array.isArray(data[imageName])){
                                // 画像が新規に追加された場合
                                formData.append("file", data[imageName][0]);
                            }else{
                                // 編集・コピーの場合で既に登録されたファイルがあり、パスの情報を持っている場合
                                formData.append("file", null);
                            }
                            // editDataからは画像の情報を削除する
                            delete data[imageName];
                        }else{
                            // 画像が追加されず、nullの場合
                            data[imageName] = "delete";
                            formData.append("file", null);
                        }
                    });

                    // フォーム入力データ準備
                    formData.append("template", new Blob([angular.toJson(data)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            edit: {
                method:'POST', 
                url:'/admin/api/job-template/edit/:id', 
                id:'@id',
                transformRequest: function (data) {
                    var formData = new FormData();

                    // 画像ファイル準備
                    ["mainImg"].forEach(function (imageName) {
                        if (data[imageName] && data[imageName] != "delete") {
                            if(Array.isArray(data[imageName])){
                                // 画像が新規に追加された場合
                                formData.append("file", data[imageName][0]);
                            }else{
                                // 編集・コピーの場合で既に登録されたファイルがあり、パスの情報を持っている場合
                                formData.append("file", null);
                            }
                            // editDataからは画像の情報を削除する
                            delete data[imageName];
                        }else{
                            // 画像が追加されず、nullの場合
                            data[imageName] = "delete";
                            formData.append("file", null);
                        }
                    });

                    // フォーム入力データ準備
                    formData.append("template", new Blob([angular.toJson(data)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            delete: {
                method:'POST', 
                url:'/admin/api/job-template/delete/:id'
            }            

        });
    }]);
    //HBLAB 20210311 Get all alliance domains
    app.factory('allianceDomains', ['$resource', function($resource) {
        return $resource('/admin/api/alliance/domains', {
            get: {
                method:'GET',
                url:'/admin/api/alliance/domains'
            }
        });
    }]);
})();