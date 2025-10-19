(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('adminPaymentStatementResource', ['$resource', function($resource) {
        return $resource('/admin/api/payment_statement/:id', { id:'@id' }, {
            uploadCsv: {
                method:'POST', 
                isArray:false, 
                url:'/admin/api/payment_statement/upload_csv',
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("csv", data.csv);
                    
                    return formData;
                }, 
                headers: { 'Content-Type': undefined }
            },
            uploadCsvNew: {
                method:'POST',
                isArray:false,
                url:'/admin/api/payment_statement/upload_csv_v2',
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
                url:'/admin/api/payment_statement/register/validate',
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