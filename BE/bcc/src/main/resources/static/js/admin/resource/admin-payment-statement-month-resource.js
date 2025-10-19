(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('adminPaymentStatementMonthResource', ['$resource', function($resource) {
        return $resource('/admin/api/payment_statement_month/:paymentMonthId', { paymentMonthId:'@paymentMonthId' }, {
        		getPage: { method:'GET', url:'/admin/api/payment_statement_month/:number/:size' },
            uploadPaymentMonthCsv: {
                method:'POST',
                isArray:false,
                url:'/admin/api/payment_statement_month/upload_csv',
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("csv", data.csv);

                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            uploadPaymentMonthCsvNew: {
                method:'POST',
                isArray:false,
                url:'/admin/api/payment_statement_month/upload_csv_v2',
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
                method:'POST',
                url: '/admin/api/payment_statement_month/delete/:paymentMonthId',
                paymentMonthId:'@paymentMonthId',
                headers: { 'Content-Type': undefined }
            }
        });
    }]);
})();