(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('adminPaymentRecordResource', ['$resource', function($resource) {
        return $resource('/admin/api/payment_record/:id', { id:'@id' }, {
        		getPage: { method:'GET', url:'/admin/api/payment_record/:number/:size' },
            uploadCsv: {
                method:'POST', 
                isArray:false, 
                url:'/admin/api/payment_record/upload_csv',
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("csv", data.csv);
                    
                    return formData;
                }, 
                headers: { 'Content-Type': undefined }
            },
            registerValidate: {
                method:'POST', 
                isArray:false, 
                url:'/admin/api/payment_record/register/validate',
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("file", data);
                    
                    return formData;
                }, 
                headers: { 'Content-Type': undefined }
            },
            updateStatusBatchPaymentRecords: {
                method:'POST',
                url:'/admin/api/payment/update-status',
                transformRequest: function (data) {
                    var formData = new FormData();

                    formData.append("status", data.status);
                    formData.append("recordSelectedList", data.recordSelectedList);

                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
        });
    }]);
})();