(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('jobTemplateResource', ['$resource', function($resource) {
        return $resource('/client/api/job-template/:id', { id:'@id' }, {
            getList: {
                method:'GET',
                isArray:true,  
                url:'/client/api/job-template/list'
            },
            edit: {
                method:'POST', 
                url:'/admin/api/job-template/register', 
                transformRequest: function (data) {
                    var formData = new FormData();

                    // 不用なデータを送信データから削除するため、データをコピー（画像ファイルは正しくコピーできない）
                    var editData = angular.copy(data);

                    // 画像ファイルの準備
                    ["mainImg", "img1", "img2", "img3", "recommendImg"].forEach(function (imageName) {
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

                    formData.append("template", new Blob([angular.toJson(editData)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            copy: {
                method:'POST',
                isArray:false,
                url:'/client/api/job/template/copy/:id',
                id:'@id',
                params: {
                    kind: '@kind',
                    modelIds: '@modelIds'
                },
                headers: { 'Content-Type': undefined }
            }        
        });
    }]);
})();