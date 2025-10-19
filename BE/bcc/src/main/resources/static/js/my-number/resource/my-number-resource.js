(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('myNumberResource', ['$resource', function($resource) {
        return $resource('/my_number/api/:id', { id:'@id' },{
            //getClient: { method:'GET', url:'/client/api/client' },
            register: {
                method:'POST',
                isArray:false,
                url:'/my_number/api/register',
                //id:'@id',
                transformRequest: function (input, headersGetter) {

                    var data = input.data;
                    var csrf = input.csrf;

                    var formData = new FormData();

                    formData.append("_csrf", input.csrf);

                    // 不用なデータを送信データから削除するため、データをコピー（画像ファイルは正しくコピーできない）
                    var editData = angular.copy(data);

                    // 画像ファイルの準備
                    ["image1", "image2", "image3", "image4"].forEach(function (imageName) {
                        if (data[imageName]) {

                            if (Array.isArray(data[imageName])) {
                                // 画像が新規に追加された場合
                                formData.append("file", data[imageName][0]);
                            }

                            // editDataからは画像の情報を削除する
                            delete editData[imageName];
                        }
                    });

                    formData.append("my_number", new Blob([angular.toJson(editData)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            }
        });
    }]);
})();