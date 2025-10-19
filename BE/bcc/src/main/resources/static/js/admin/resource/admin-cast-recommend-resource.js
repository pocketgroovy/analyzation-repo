(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('recommendResource', ['$resource', function($resource) {
        return $resource('/admin/api/cast-recommend/:id', { id:'@id' }, {

            getPage: { method:'GET', url:'/admin/api/cast-recommend/:number/:size' },
            getList: {
                method:'GET',
                isArray:true,
                url:'/admin/api/cast-recommend/list'
            },
            details:{
                method:'GET',
                url:'/admin/api/cast-recommend/detail/:jobId/:modelId',
                jobId:'@jobId',
                modelId:'@modelId',
                transformRequest: function (data) {
                    var formData = new FormData();
                    var editData = angular.copy(data);
                    formData.append("recommendDetail", new Blob([angular.toJson(editData)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            }
        });
    }]);
})();