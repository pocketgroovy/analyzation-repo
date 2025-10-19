(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('clientResource', ['$resource', function($resource) {
        return $resource('/client/api/client/:id', { id:'@id' },{
        		getClient: { method:'GET', url:'/client/api/client' },
        		getClientHeaderInfo: { method:'GET', url:'/client/api/client-header-info' },
        		getAllianceClient: { method:'GET', url:'/client/api/alliance-client' },
            edit: {
                method:'POST', 
                isArray:false, 
                url:'/client/api/client/edit/:id', 
                id:'@id', 
                transformRequest: function (data, headersGetter) {
                    var formData = new FormData();

                    // 不用なデータを送信データから削除するため、データをコピー（画像ファイルは正しくコピーできない）
                    var editData = angular.copy(data);


                    // 画像ファイルの準備
                    //["identification1", "identification2"].forEach(function (imageName) {
                    ["icon"].forEach(function (imageName) {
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

                    formData.append("client", new Blob([angular.toJson(editData)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            request: {
                method:'POST', 
                isArray:false, 
                url:'/client/api/client/request', 
                transformRequest: function (data, headersGetter) {
                    var formData = new FormData();

                    // 不用なデータを送信データから削除するため、データをコピー（画像ファイルは正しくコピーできない）
                    var editData = angular.copy(data);

                    // 画像ファイルの準備
                    //["identification1", "identification2"].forEach(function (imageName) {
                    ["identification1", "identification2", "identification3", "identification4"].forEach(function (imageName) {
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
            getCastgenreList: { method: 'GET', url: '/client/api/client/castgenreList',isArray: true},
            getCastByTagId: { method: 'GET', url: '/api/cast/:tagId',isArray: true}
        });
    }]);
})();