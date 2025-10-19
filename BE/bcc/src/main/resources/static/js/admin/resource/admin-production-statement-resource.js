(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('adminPaymentStatementProductionResource', ['$resource', function($resource) {
        return $resource('/admin/api/payment_statement/:id', { id:'@id' }, {
            uploadCsv: {
                method:'POST', 
                isArray:false, 
                url:'/admin/api/production/payment-statement/upload_csv_id',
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