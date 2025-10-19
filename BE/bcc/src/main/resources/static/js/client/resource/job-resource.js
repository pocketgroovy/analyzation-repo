(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('jobCheckResource',["$resource",function($resource){
        return $resource('/client/api/job/validate');
    }]).factory('jobResource', ['$resource', function($resource) {
        return $resource('/client/api/job/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/client/api/job/:number/:size' },
            getJob: { method:'GET', url:'/client/api/job/:id/get' },
            postDeleteJob: { 
                method:'POST', 
                isArray:false, 
                url:'/client/api/job/delete/:id', 
                id:'@id',
                headers: { 'Content-Type': undefined }
            },
            getSubscriberCount: { method:'GET', url:'/client/api/job/:id/count' },
            edit: {
                method:'POST', 
                isArray:false, 
                url:'/client/api/job/:id', 
                id:'@id', 
                transformRequest: function (data, headersGetter) {
                    var formData = new FormData();

                    // 不用なデータを送信データから削除するため、データをコピー（画像ファイルは正しくコピーできない）
                    var editData = angular.copy(data.job);

                    delete editData.jobToken;
                    delete editData.jobType;
                    delete editData.approvalStatus;
                    delete editData.approvalNotes;
                    delete editData.passLevel;

                    // コピー、または否認された案件の場合はcopyIdを送る
                    if(data.job.approvalStatus == 3 || data.newFlag){
                        delete editData.id;
                        delete editData.jobId;
                        delete editData.version;
                        delete editData.newFlag;
                    }else{
                        editData.jobId = data.job.id;
                    }

                    // 画像ファイルの準備
                    ["mainImg", "img1", "img2", "img3"].forEach(function (imageName) {
                        if (data.job[imageName] && data.job[imageName] != "delete") {
                            if(Array.isArray(data.job[imageName])){
                                // 画像が新規に追加された場合
                                formData.append("file", data.job[imageName][0]);
                            }else{
                                // 編集・コピーの場合で既に登録されたファイルがあり、パスの情報を持っている場合
                                formData.append("file", new Blob([angular.toJson(data.job[imageName])], {type: "application/json"}));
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
            validate: {
                method:'POST', 
                isArray:false, 
                url:'/client/api/job/validate',
                transformRequest: function (data, headersGetter) {
                    var formData = new FormData();

                    // 不用なデータを送信データから削除するため、データをコピー（画像ファイルは正しくコピーできない）
                    var editData = angular.copy(data.job);

                    delete editData.jobToken;
                    delete editData.jobType;
                    delete editData.approvalStatus;
                    delete editData.approvalNotes;
                    delete editData.passLevel;

                    // コピー、または否認された案件の場合はcopyIdを送る
                    if(data.job.approvalStatus == 3 || data.newFlag){
                        editData.copyId = data.job.id;
                        delete editData.id;
                        delete editData.jobId;
                        delete editData.version;
                        delete editData.newFlag;
                    }else{
                        editData.jobId = data.job.id;
                    }

                    // 画像ファイルの準備
                    ["mainImg", "img1", "img2", "img3"].forEach(function (imageName) {
                        if (data.job[imageName]) {
                            if(Array.isArray(data.job[imageName])){
                                // 画像が新規に追加された場合
                                formData.append("file", data.job[imageName][0]);
                            }else{
                                // 編集・コピーの場合で既に登録されたファイルがあり、パスの情報を持っている場合
                                formData.append("file", new Blob([angular.toJson(data.job[imageName])], {type: "application/json"}));
                            }
                        }else{
                            // 画像が追加されず、nullの場合
                            formData.append("file", new Blob([angular.toJson(null)], {type: "application/json"}));
                        }
                        // editDataからは画像の情報を削除する
                        delete editData[imageName];
                    });

                    formData.append("job", new Blob([angular.toJson(editData)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            extension: {
                method:'POST', 
                isArray:false, 
                url:'/client/api/job/extension/:id', 
                id:'@id', 
                transformRequest: function (data, headersGetter) {
                    var formData = new FormData();

                    var editData = angular.copy(data.job);

                    // 画像ファイルの準備
                    ["mainImg", "img1", "img2", "img3"].forEach(function (imageName) {
                        if (data.job[imageName]) {
                            if(Array.isArray(data.job[imageName])){
                                // 画像が新規に追加された場合
                                formData.append("file", data.job[imageName][0]);
                            }else{
                                // 編集・コピーの場合で既に登録されたファイルがあり、パスの情報を持っている場合
                                formData.append("file", new Blob([angular.toJson(data.job[imageName])], {type: "application/json"}));
                            }
                        }else{
                            // 画像が追加されず、nullの場合
                            formData.append("file", new Blob([angular.toJson(null)], {type: "application/json"}));
                        }
                        // editDataからは画像の情報を削除する
                        delete editData[imageName];
                    });

                    formData.append("job", new Blob([angular.toJson(editData)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            getListSubscriber: {
                method:'GET',
                url:'/client/api/job/list-cast/:id',
                id:'@id',
                isArray:true,
            },
            getListCastRandom: {
                method:'GET',
                url:'/api/cast-registered/:tagId',
                isArray:true,
            }
        });
    }])
    .factory('draftJobResource',["$resource",function($resource){
        return $resource('/client/api/job/draft', { id:'@id' }, {
            draft: {
                method:'POST',
                isArray:false,
                url:'/client/api/job/draft/:id',
                transformRequest: function (data, headersGetter) {
                    var formData = new FormData();

                    // 不用なデータを送信データから削除するため、データをコピー（画像ファイルは正しくコピーできない）
                    var editData = angular.copy(data.job);

                    delete editData.jobToken;
                    delete editData.jobType;
                    delete editData.approvalStatus;
                    delete editData.approvalNotes;
                    delete editData.passLevel;

                    // 画像ファイルの準備
                    ["mainImg", "img1", "img2", "img3"].forEach(function (imageName) {
                        if (data.job[imageName] && data.job[imageName] != "delete") {
                            if(Array.isArray(data.job[imageName])){
                                // 画像が新規に追加された場合
                                formData.append("file", data.job[imageName][0]);
                            }else{
                                // 編集・コピーの場合で既に登録されたファイルがあり、パスの情報を持っている場合
                                formData.append("file", new Blob([angular.toJson(data.job[imageName])], {type: "application/json"}));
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
            draftRecruitmentOffer: {
                method:'POST',
                isArray:false, 
                url:'/client/api/job/draft/:id',
                transformRequest: function (data, headersGetter) {
                    var formData = new FormData();

                    // 不用なデータを送信データから削除するため、データをコピー（画像ファイルは正しくコピーできない）
                    var editData = angular.copy(data.job);

                    delete editData.jobToken;
                    delete editData.jobType;
                    delete editData.approvalStatus;
                    delete editData.approvalNotes;
                    delete editData.passLevel;

                    // 画像ファイルの準備
                    ["mainImg", "img1", "img2", "img3"].forEach(function (imageName) {
                        if (data.job[imageName] && data.job[imageName] != "delete") {
                            if(data.job[imageName] instanceof File){
                                // 画像が新規に追加された場合
                                formData.append("file", data.job[imageName]);
                            }else{
                                // 編集・コピーの場合で既に登録されたファイルがあり、パスの情報を持っている場合
                                formData.append("file", new Blob([angular.toJson(data.job[imageName])], {type: "application/json"}));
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
            }
        });
    }])
    .factory('jobPastOfferResource', ['$resource', function($resource) {
        return $resource('/client/api/job/past/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/client/api/job/past/:number/:size' },
            copy: {
                method:'POST',
                isArray:false,
                url:'/client/api/job/past/copy/:id',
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
