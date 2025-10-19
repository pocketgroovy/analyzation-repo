(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.factory('modelSearchResource', ['$resource', function($resource) {
		return $resource('/client/api/cast/model/:id', { id:'@id' }, {
			getPage: { method:'GET', url:'/client/api/cast/search' },
			getMessage: { 
				method:'GET', 
				url:'/client/api/cast/model/time/:id/:profileCode',
				id:'@id',
				profileCode:'@profileCode',
                headers: { 'Content-Type': undefined }
			}
		});
	}]);
})();