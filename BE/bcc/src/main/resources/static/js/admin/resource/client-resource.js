(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('clientResource', ['$resource', function($resource) {
        return $resource('/admin/api/client/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/admin/api/client/:number/:size' },
            getClient: {method: 'GET', url: '/admin/api/client/info/:clientId'},
            edit: {
                method:'POST', 
                isArray:false, 
                url:'/admin/api/client/edit/:id', 
                id:'@id', 
                transformRequest: function (data, headersGetter) {
                    var formData = new FormData();

                    // 不用なデータを送信データから削除するため、データをコピー（画像ファイルは正しくコピーできない）
                    var editData = angular.copy(data.edit);


                    // 画像ファイルの準備
                    ["identification1", "identification2","identification3","identification4"].forEach(function (imageName) {
                        if (data.client[imageName] && data.client[imageName] != "delete") {
                            if(Array.isArray(data.client[imageName])){
                                // 画像が新規に追加された場合
                                formData.append("file", data.client[imageName][0]);
                            }else{
                            	console.log(data.client[imageName]);
                                // 編集・コピーの場合で既に登録されたファイルがあり、パスの情報を持っている場合
                                formData.append("file", new Blob([angular.toJson(data.client[imageName])], {type: "application/json"}));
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
            outputCsv: { method:'GET', url:'/admin/api/clientCsv' },
            activateClient: { method:'POST', url:'/admin/api/clientActivate/:id'},
        });
    }]);
})();