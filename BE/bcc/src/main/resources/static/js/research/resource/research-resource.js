(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('researchResource', ['$resource', function($resource) {
        return $resource('/research/api/twitter/:id', { id:'@id' }, {
            getTwitterDaily: {
                //isArray: true,
                method:'GET',
                url:'/research/api/twitter_daily/:talentId'
            },
            getTwitterWeekly: {
                method:'GET',
                url:'/research/api/twitter_weekly/:talentId'
            },
            getTwitterMonthly: {
                method:'GET',
                url:'/research/api/twitter_monthly/:talentId'
            },
            getInstagramDaily: {
                method: 'GET',
                url:'/research/api/instagram_daily/:talentId'
            },
            getInstagramWeekly: {
                method: 'GET',
                url:'/research/api/instagram_weekly/:talentId'
            },
            getInstagramMonthly: {
                method: 'GET',
                url:'/research/api/instagram_monthly/:talentId'
            }
        });
    }]);
})();