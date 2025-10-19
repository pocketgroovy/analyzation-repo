(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('agencyResource', ['$resource', function($resource) {
        return $resource('/admin/api/agency/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/admin/api/agency/:number/:size' },
            getPageWithAgencyLight: { method:'GET', url:'/admin/api/agency-light/:number/:size' },
            getList: { method:'GET', url:'/admin/api/agency/list' },
            getAffiliationList: { method:'GET', url:'/admin/api/affiliation/list' },
            edit: {
                method:'POST', 
                url:'/admin/api/agency/edit/:id', 
                id:'@id',
                transformRequest: function (data) {
                    var formData = new FormData();

                    // 不用なデータを送信データから削除するため、データをコピー（画像ファイルは正しくコピーできない）
                    var editData = angular.copy(data);

                    // 画像ファイルの準備
                    ["castListImg", "castPanelImg", "clientLogoImg", "clientBackgroundImg", "clientAboutImg1", "clientAboutImg2"].forEach(function (imageName) {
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

                    formData.append("agency", new Blob([angular.toJson(editData)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            validateEmail: {
                method: 'GET',
                url: '/admin/api/validateEmail/',
                params: {
                    email: '@email'
                }
            }
        });
    }]);
})();