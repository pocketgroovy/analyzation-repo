(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('offerRecruitmentResource', ['$resource', function($resource) {
        return $resource('/enterprise/api/offer/recruitment/:id', { id:'@id' }, {
            getSubscriberCastInfo: { method:'GET', url:'/enterprise/api/offer/recruitment/detail/cast/:jobId' }
        });
    }])
})();
