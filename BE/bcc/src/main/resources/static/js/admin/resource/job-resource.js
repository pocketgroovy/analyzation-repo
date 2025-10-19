(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('jobResource', ['$resource', function($resource) {
        return $resource('/admin/api/job/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/admin/api/job/:number/:size' },
            edit: {
                method:'POST', 
                url:'/admin/api/job/edit/:id', 
                id:'@id',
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

                    formData.append("job", new Blob([angular.toJson(editData)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            saveCastServiceFee: {
                method:'POST',
                url:'/admin/api/job/service-fee/:id',
                id:'@id',
                params: {
                    serviceCastFee: '@serviceCastFee'
                }
            },
            checkCallClientId: {
                method:'POST',
                url:'/admin/api/job/find/:id',
                id:'@id',
                headers: { 'Content-Type': undefined },

            },

            getClientName: {
               method:'POST',
               url:'/admin/api/job/clientName/:id/',
               id:'@id',
               headers: { 'Content-Type': undefined },
             },

            updateSettlementCompleteAutoMessage:{
                method:'POST',
            	url:'/admin/api/job/updateAutoMessage/:id',
            	id:'@id',
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("autoMessageOfferDtoList", new Blob([angular.toJson(data.autoMessageOfferDtoList)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            getSettlementCompleteAutoMessage:{
                methos:'GET',
                url:'/admin/api/job/getAutoMessage/:id'
            },
            postIncludeFlg: { method:'POST', url:'/admin/api/job/include/:id', id:'@id', params: {
            	includeFlg: '@includeFlg'
            }},
            getJobById: { method: 'GET', url: '/admin/api/job/:id', id: '@id' }, // get job by job id
            getAutoMessageOffer:{
                method:'GET',
                url:'/admin/api/job/getAutoMessageOffer/:offerId/:offerStatus'
            }
        });
    }]);
})();
