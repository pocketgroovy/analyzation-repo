(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('adminPaymentStatementProductionMonthResource', ['$resource', function($resource) {
        return $resource('/admin/api/payment_statement_month/:paymentMonthId', { paymentMonthId:'@paymentMonthId' }, {
        		getPage: { method:'GET', url:'/admin/api/production/payment-statement/:number/:size' },
            uploadPaymentMonthCsv: {
                method:'POST',
                isArray:false,
                url:'/admin/api/production/payment-statement/upload_csv_month',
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
                url:'/admin/api/payment_statement_month/register/validate',
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("file", data);
                    
                    return formData;
                }, 
                headers: { 'Content-Type': undefined }
            },
            deletePayment: {
                method:'DELETE',
                url: '/admin/api/production/payment-statement/:paymentMonthId',
                paymentMonthId:'@paymentMonthId',
                headers: { 'Content-Type': undefined }
            }
        });
    }]);
})();