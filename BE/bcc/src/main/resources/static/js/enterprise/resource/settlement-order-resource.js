(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('settlementOrderResource', ['$resource', function($resource) {
        return $resource('/settlement-order/api', { id:'@id' }, {
            getCaluculateJob: { method:'GET', url:'/settlement-order/api/jobs/:id/calculate' },
            getCaluculateOffer: { method:'GET', url:'/settlement-order/api/offers/:id/calculate' },
            getUpdateCaluculateJob: { 
                method:'POST', 
                url:'/settlement-order/api/updatejobs/:id/calculate/:messageId',
                id:'@id', 
                params: {
                    messageId: '@messageId'
                },
                headers: { 'Content-Type': undefined }
            },
            getUpdateCaluculateOffer: { 
                method:'POST', 
                url:'/settlement-order/api/updateoffers/:id/calculate/:messageId',
                id:'@id', 
                params: {
                    messageId: '@messageId'
                },
                headers: { 'Content-Type': undefined }
            },
            pay: { method:'POST', url:'/settlement-order/api/pay' },
            updatePayment: { 
                method:'POST', 
                url:'/enterprise/api/updatePayment/:id',
                id:'@id', 
                transformRequest: function (data) {
                    var formData = new FormData();

                    var editData = angular.copy(data);
                    formData.append("credit", new Blob( [angular.toJson(editData.credit)], {type : "application/json"}));

                    return formData;
                }, 
                headers: { 'Content-Type': undefined }
            }
        });
    }]);
})();