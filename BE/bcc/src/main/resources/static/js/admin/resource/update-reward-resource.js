(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('updateRewardResource', ['$resource', function($resource) {
        return $resource('/admin/api/reward/:id', { id:'@id' }, {
            uploadCsv: {
                method:'POST',
                isArray:false,
                url:'/admin/api/reward/upload',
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
                url:'/admin/api/reward/validate',
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("file", data);

                    return formData;
                },
                headers: { 'Content-Type': undefined }
            }
        });
    }]);
})();