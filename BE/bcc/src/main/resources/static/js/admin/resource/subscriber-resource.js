(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('subscriberResource', ['$resource', function($resource) {
        return $resource('/admin/api/subscriber/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/admin/api/subscriber/:number/:size' },
            getLightSubscribers: { method:'GET', url:'/admin/api/subscriber_light/:number/:size' },
            getSubscriberCountry: {
                method: 'GET',
                url: '/admin/api/subscriber_country/:id',
                id: '@id',
                params: {
                    jobType: '@jobType'
                }
            },
            updateSubscriber: {
                method:'PUT',
                url:'/admin/api/subscriber/update/:id',
                id:'@id',
                params: {
                    jobType: '@jobType',
                    workEndDatetime: '@workEndDatetime',
                    remarks: '@remarks'
                },
                headers: { 'Content-Type': undefined }
            },
            outputCsv: { method:'GET', url:'/admin/api/subscriberCsv/:id', id:'@id' },
            updateRemuneration: {
                method:'PUT',
                url:'/admin/api/updatePayment/:id/:remunerationid/:status',
                id:'@id',
                params: {
                    status: '@status',
                    remunerationid: '@remunerationid'
                },
                headers: { 'Content-Type': undefined }
            }
        });
    }]);
})();