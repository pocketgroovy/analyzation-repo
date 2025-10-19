(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('adminJobResource', ['$resource', function($resource) {
        return $resource('/admin/api/change-discount-number/:jobId', { jobId:'@jobId' }, {
            changeDiscountNumber:{
                method:'POST',
                url:'/admin/api/change-discount-number/:jobId',
                jobId:'@jobId',
                transformRequest: function (data) {
                    var formData = new FormData();
                    var type = "application/json";
                    console.log(data);
                    formData.append("discountNumber", new Blob([angular.toJson(data.discountNumber)], {type: type}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            }
        });
    }]);
})();