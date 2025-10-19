(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('allianceResource', ['$resource', function($resource) {
        return $resource('/admin/api/alliance/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/admin/api/alliance/:number/:size' },
            getList: {
                method:'GET',
                isArray:true,  
                url:'/admin/api/alliance/list'
            },
            getShowCastFlgOption: {
                method:'GET',
                url:'/admin/api/alliance/show-cast-flg'
            },
            add: {
                method:'POST', 
                url:'/admin/api/alliance/register', 
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("alliance", new Blob([angular.toJson(data)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            existsTagId: {
                method:'GET',
                url:'/admin/api/alliance/existsTagId',
                params: {
                    genreTag: '@genreTag',
                    recommendTag: '@recommnedTag'
                },
                headers: { 'Content-Type': undefined }
            },
            edit: {
                method:'POST', 
                url:'/admin/api/alliance/edit/:id', 
                id:'@id',
                transformRequest: function (data) {
                    var formData = new FormData();

                    // 不用なデータを送信データから削除するため、データをコピー（画像ファイルは正しくコピーできない）
                    var editData = angular.copy(data.edit);

                    // 画像ファイルの準備
                    ["ogImage", "favicon", "logoImg", "loginHeaderBackgroundImg", "loginHeaderImg"].forEach(function (imageName) {
                        if (data.edit[imageName] && data.edit[imageName] != "delete") {
                            if(Array.isArray(data.edit[imageName])){
                                // 画像が新規に追加された場合
                                formData.append("file", data.edit[imageName][0]);
                            }else{
                                // 編集・コピーの場合で既に登録されたファイルがあり、パスの情報を持っている場合
                                formData.append("file", new Blob([angular.toJson(data.edit[imageName])], {type: "application/json"}));
                            }
                            // editDataからは画像の情報を削除する
                            delete editData[imageName];
                        }else{
                            // 画像が追加されず、nullの場合
                            editData[imageName] = "delete";
                            formData.append("file", new Blob([angular.toJson(null)], {type: "application/json"}));
                        }
                    });

                    formData.append("allianceCustom", new Blob([angular.toJson(editData)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            getAllianceProfileLimited: {
                method: 'GET',
                url: '/admin/api/alliance/profile/:id'
            },
            editProfileLimited: {
                method:'POST',
                url:'/admin/api/alliance/profile/edit/:id',
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("alliance", new Blob([angular.toJson(data.alliance)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
        });
    }]);
})();