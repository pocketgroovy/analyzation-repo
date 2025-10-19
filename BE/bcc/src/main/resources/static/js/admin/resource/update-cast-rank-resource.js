(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('updateCastRankResource', ['$resource', function($resource) {
        return $resource('/admin/api/cast_rank/:id', { id:'@id' }, {
            uploadCsv: {
                method:'POST',
                isArray:false,
                url:'/admin/api/cast_rank/upload',
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("file", data);

                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            validate: {
                method:'POST',
                isArray:false,
                url:'/admin/api/cast_rank/validate',
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("file", data);

                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
        });
    }]);
})();