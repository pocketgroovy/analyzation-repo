(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('offerResource', ['$resource', function($resource) {
        return $resource('/client/api/offer/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/client/api/offer/:number/:size' },
            updateStatus: {
                method:'PUT',
                url:'/client/api/offer/status/:id',
                id:'@id',
                params: {
                    status: '@status',
                    statusText: '@statusText'
                },
                headers: { 'Content-Type': undefined }
            },
            edit: {
                method:'POST',
                url:'/client/api/offer/talent',
                headers: { 'Content-Type': undefined }
            },
            post: {
                method: 'POST',
                url: 'client/api/offer/cast',
                castId:'@castId',
                transformRequest: function (data) {
                    var formData = new FormData();

                    // 不用なデータを送信データから削除するため、データをコピー（画像ファイルは正しくコピーできない）
                    var editData = angular.copy(data.offer);

                    delete editData.jobToken;
                    delete editData.jobType;
                    delete editData.approvalStatus;
                    delete editData.approvalNotes;
                    delete editData.passLevel;

                    // コピー、または否認された案件の場合はcopyIdを送る
                    if(data.offer.approvalStatus == 3 || data.offer.newFlag){
                        delete editData.id;
                        delete editData.jobId;
                        delete editData.version;
                        delete editData.newFlag;
                    }else{
                        editData.jobId = data.offer.id;
                        editData.copyId = data.offer.id;
                    }

                    // 画像ファイルの準備
                    ["mainImg", "img1", "img2", "img3"].forEach(function (imageName) {

                        if (data.offer[imageName] && data.offer[imageName] != "delete") {

                            if(Array.isArray(data.offer[imageName])){
                                // 画像が新規に追加された場合
                                formData.append("file", data.offer[imageName][0]);
                            }else{
                                // 編集・コピーの場合で既に登録されたファイルがあり、パスの情報を持っている場合
                                formData.append("file", new Blob([angular.toJson(data.offer[imageName])], {type: "application/json"}));
                            }
                            // editDataからは画像の情報を削除する
                            delete editData[imageName];
                        }else{
                            // 画像が追加されず、nullの場合
                            editData[imageName] = "delete";
                            formData.append("file", new Blob([angular.toJson(null)], {type: "application/json"}));
                        }
                    });
                    formData.append("offer", new Blob([angular.toJson(editData)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            draft: {
                method: 'POST',
                url: 'client/api/offer/draft',
                castId:'@castId',
                transformRequest: function (data) {
                    var formData = new FormData();

                    // 不用なデータを送信データから削除するため、データをコピー（画像ファイルは正しくコピーできない）
                    var editData = angular.copy(data.offer);

                    delete editData.jobToken;
                    delete editData.jobType;
                    delete editData.approvalStatus;
                    delete editData.approvalNotes;
                    delete editData.passLevel;

                    // コピー、または否認された案件の場合はcopyIdを送る
                    if(data.offer.approvalStatus == 3 || data.offer.newFlag){
                        delete editData.id;
                        delete editData.jobId;
                        delete editData.version;
                        delete editData.newFlag;
                    }else{
                        editData.jobId = data.offer.id;
                        editData.copyId = data.offer.id;
                    }

                    // 画像ファイルの準備
                    ["mainImg", "img1", "img2", "img3"].forEach(function (imageName) {

                        if (data.offer[imageName] && data.offer[imageName] != "delete") {

                            if(Array.isArray(data.offer[imageName])){
                                // 画像が新規に追加された場合
                                formData.append("file", data.offer[imageName][0]);
                            }else{
                                // 編集・コピーの場合で既に登録されたファイルがあり、パスの情報を持っている場合
                                formData.append("file", new Blob([angular.toJson(data.offer[imageName])], {type: "application/json"}));
                            }
                            // editDataからは画像の情報を削除する
                            delete editData[imageName];
                        }else{
                            // 画像が追加されず、nullの場合
                            editData[imageName] = "delete";
                            formData.append("file", new Blob([angular.toJson(null)], {type: "application/json"}));
                        }
                    });
                    formData.append("offer", new Blob([angular.toJson(editData)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            draftDesignationOffer: {
                method: 'POST',
                url: 'client/api/offer/draft',
                castId:'@castId',
                transformRequest: function (data) {
                    var formData = new FormData();

                    // 不用なデータを送信データから削除するため、データをコピー（画像ファイルは正しくコピーできない）
                    var editData = angular.copy(data.offer);

                    delete editData.jobToken;
                    delete editData.jobType;
                    delete editData.approvalStatus;
                    delete editData.approvalNotes;
                    delete editData.passLevel;

                    // コピー、または否認された案件の場合はcopyIdを送る
                    if(data.offer.approvalStatus == 3 || data.offer.newFlag){
                        delete editData.id;
                        delete editData.jobId;
                        delete editData.version;
                        delete editData.newFlag;
                    }else{
                        editData.jobId = data.offer.id;
                        editData.copyId = data.offer.id;
                    }

                    // 画像ファイルの準備
                    ["mainImg", "img1", "img2", "img3"].forEach(function (imageName) {

                        if (data.offer[imageName] && data.offer[imageName] != "delete") {

                            if(data.offer[imageName] instanceof File){
                                // 画像が新規に追加された場合
                                formData.append("file", data.offer[imageName]);
                            }else{
                                // 編集・コピーの場合で既に登録されたファイルがあり、パスの情報を持っている場合
                                formData.append("file", new Blob([angular.toJson(data.offer[imageName])], {type: "application/json"}));
                            }
                            // editDataからは画像の情報を削除する
                            delete editData[imageName];
                        }else{
                            // 画像が追加されず、nullの場合
                            editData[imageName] = "delete";
                            formData.append("file", new Blob([angular.toJson(null)], {type: "application/json"}));
                        }
                    });
                    formData.append("offer", new Blob([angular.toJson(editData)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            }
        });
    }])
    .factory('offerModelResource', ['$resource', function($resource) {
        return $resource('/client/api/offer/:id', { id:'@id' }, {
            edit: {
                method: 'POST',
                url:'/client/api/offer/model'
            },
            headers: {'Content-Type': undefined }
        });
    }])
    .factory('modelEditOfferResource', ['$resource', function($resource) {
        return $resource('/client/api/offer/model/:id', { id:'@id' }, {
            edit: {
                method: 'POST',
                url:'/client/api/offer/model/:id',
                id:'@id'
            },
            headers: {'Content-Type': undefined }
        });
    }])
    .factory('talentEditOfferResource', ['$resource', function($resource) {
        return $resource('/client/api/offer/talent/:id', { id:'@id' }, {
            edit: {
                method: 'POST',
                url:'/client/api/offer/talent/:id',
                id:'@id'
            },
            headers: {'Content-Type': undefined }
        });
    }]);
})();
