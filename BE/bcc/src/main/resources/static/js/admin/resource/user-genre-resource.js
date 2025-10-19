(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('userGenreResource', ['$resource', function($resource) {
        return $resource('/admin/api/user/genre/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/admin/api/user/genre/:number/:size' },
            edit: {
                method:'POST', 
                isArray:false, 
                url:'/admin/api/user/genre/:id', 
                id:'@id', 
                transformRequest: function (data, headersGetter) {
                    var formData = new FormData();

                    // 不用なデータを送信データから削除するため、データをコピー（画像ファイルは正しくコピーできない）
                    var editData = angular.copy(data);
                    let smallImages = data.model.smallImages;
                    for(var i = 0;i < smallImages.length;i++){
                        let fileName = 'blob';
                        if (smallImages[i].name) {
                            fileName = smallImages[i].name;
                        }
                        formData.append("icons",smallImages[i],fileName);
                    }
                    // 画像ファイルの準備
                    ["bmsImageHash1", "image2", "image3", "image4"].forEach(function (imageName) {
                        if (data.model[imageName] && data.model[imageName] != "delete") {
                            if(Array.isArray(data.model[imageName])){
                                // 画像が新規に追加された場合
                                formData.append("file", data.model[imageName][0]);
                            }else{
                                // 編集・コピーの場合で既に登録されたファイルがあり、パスの情報を持っている場合
                                formData.append("file", new Blob([angular.toJson(data.model[imageName])], {type: "application/json"}));
                            }
                            // editDataからは画像の情報を削除する
                            delete editData.model[imageName];
                        }else{
                            // 画像が追加されず、nullの場合
                            editData.model[imageName] = "delete";
                            formData.append("file", new Blob([angular.toJson(null)], {type: "application/json"}));
                        }
                    });

                    formData.append("genre", new Blob([angular.toJson(editData)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            }
        });
    }]);
})();