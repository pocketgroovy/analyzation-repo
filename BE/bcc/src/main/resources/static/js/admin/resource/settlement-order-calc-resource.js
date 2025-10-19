(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('settlementOrderCalcResource', ['$resource', function($resource) {
        return $resource('/settlement-order/api', { id:'@id' }, {
            getCaluculateJob: { method:'GET', url:'/settlement-order/api/jobs/:id/calculate' },
            getCaluculateOffer: { method:'GET', url:'/settlement-order/api/offers/:id/calculate' },
            getUpdateCaluculateJob: { 
                method:'POST', 
                url:'/settlement-order/api/updatejobs/:id/calculate/admin/:remunerationId',
                id:'@id', 
                params: {
                    remunerationId: '@remunerationId'
                },
                headers: { 'Content-Type': undefined }
            },
            getUpdateCaluculateOffer: { 
                method:'POST', 
                url:'/settlement-order/api/updateoffers/:id/calculate/admin/:remunerationId',
                id:'@id', 
                params: {
                    remunerationId: '@remunerationId'
                },
                headers: { 'Content-Type': undefined }
            },
            updatePayment: { 
                method:'POST', 
                url:'/client/api/updatePayment/:id',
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