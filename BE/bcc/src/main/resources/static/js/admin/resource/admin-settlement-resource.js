(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('adminSettlementResource', ['$resource', function($resource) {
        return $resource('/admin/api/settlement/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/admin/api/settlement/:number/:size' },
            outputCsv: {
                method:'GET',
                url:'/admin/api/paymentCsv',
                params: {
                    periodTargetValue: '@periodTargetValue',
                    startLimit: '@startLimit',
                    endLimit: '@endLimit'
                },
                headers: { 'Content-Type': undefined }
            }
        });
    }]);
})();