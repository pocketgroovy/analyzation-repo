(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('bankAccountResource', ['$resource', function ($resource) {
        return $resource('/admin/api/bankAccount/:id', {id: '@id'}, {
            uploadCsv: {
                method: 'POST',
                // isArray: true,
                url: 'api/bankAccount/csv/profileCode',
                transformRequest: function (data) {
                    let formData = new FormData();
                    formData.append("csv", data);
                    return formData;
                },
                headers: {'Content-Type': undefined}
            },
            saveBankAccount: {
                method: 'POST',
                url: '/admin/api/bank-account/:modelId'
            },
            getBanks: {
                method: 'GET',
                url: '/admin/api/banks',
                params: {
                    fullWidthKana: '@fullWidthKana',
                    pageNumber: '@pageNumber',
                    pageSize: '@pageSize'
                }
            },
            getBranches: {
                method: 'GET',
                url: '/admin/api/branches',
                params: {
                    fullWidthKana: '@fullWidthKana',
                    pageNumber: '@pageNumber',
                    pageSize: '@pageSize',
                    bankCode: '@bankCode'
                }
            },
            getBankAccount: {
                method: 'GET',
                url: '/admin/api/bank-account/:modelId',
            },
            getTax: {
                method: 'GET',
                url: '/admin/api/tax',
                params: {
                    taxCode: '@taxCode'
                }
            }
        });
    }]);
})();