(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('settlementOrderResource', ['$resource', function($resource) {
        return $resource('/admin/api/settlement/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/admin/api/settlement/:number/:size' },
            updateSettlementOrderRemarks: {
                method:'PUT',
                url:'/admin/api/settlement/update/:id',
                id:'@id',
                params: {
                    remarks: '@remarks'
                },
                headers: { 'Content-Type': undefined }
            }
        });
    }]);
})();